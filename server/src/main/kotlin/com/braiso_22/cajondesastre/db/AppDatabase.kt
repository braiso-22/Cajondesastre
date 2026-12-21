package com.braiso_22.cajondesastre.db

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

/**
 * Configuración de la base (SQL Server), leída de variables de entorno.
 *
 * - `DB_SERVER`: host del servidor, p. ej. `cajondesastre-sql.database.windows.net` o `localhost`.
 * - `DB_NAME`: nombre de la base.
 * - `DB_USER` y `DB_PASSWORD` (opcionales): si están, se usa usuario y contraseña de SQL Server. Es el modo
 *   local, contra el contenedor de `compose.yaml`; acepta su certificado autofirmado.
 * - `DB_AUTH` (opcional, sin `DB_USER`): método de autenticación de Entra ID de mssql-jdbc, para Azure SQL.
 *   Por defecto `ActiveDirectoryDefault` (usa tu `az login`); en la Container App se pone
 *   `ActiveDirectoryManagedIdentity`. Azure SQL solo acepta Entra ID: no tiene usuario/contraseña.
 */
data class DatabaseConfig(
    val server: String,
    val name: String,
    val credentials: Credentials = Credentials.EntraId(),
) {
    sealed interface Credentials {
        /** Azure SQL con Entra ID (managed identity o `az login`). */
        data class EntraId(val authentication: String = "ActiveDirectoryDefault") : Credentials

        /** Usuario y contraseña de SQL Server (contenedor local). */
        data class SqlPassword(val user: String, val password: String) : Credentials {
            override fun toString() = "SqlPassword(user=$user, password=***)"
        }
    }

    val jdbcUrl: String
        get() = "jdbc:sqlserver://$server:1433;database=$name;encrypt=true;" + when (val c = credentials) {
            is Credentials.EntraId ->
                "trustServerCertificate=false;hostNameInCertificate=*.database.windows.net;" +
                    "authentication=${c.authentication};" +
                    // La base se pausa sola (oferta free): reanudarla tarda hasta ~1 min
                    "loginTimeout=90"
            // El contenedor local usa un certificado autofirmado
            is Credentials.SqlPassword -> "trustServerCertificate=true;loginTimeout=15"
        }

    companion object {
        /** `null` si no hay base configurada (tests, desarrollo sin base). */
        fun fromEnv(env: (String) -> String? = System::getenv): DatabaseConfig? {
            fun get(name: String) = env(name)?.takeIf { it.isNotBlank() }
            val server = get("DB_SERVER") ?: return null
            val name = get("DB_NAME") ?: return null
            val user = get("DB_USER")
            val credentials = if (user != null) {
                Credentials.SqlPassword(user, get("DB_PASSWORD") ?: error("DB_USER sin DB_PASSWORD"))
            } else {
                Credentials.EntraId(get("DB_AUTH") ?: "ActiveDirectoryDefault")
            }
            return DatabaseConfig(server, name, credentials)
        }
    }
}

/** Base de datos de la app: Exposed sobre un pool de Hikari. */
class AppDatabase(config: DatabaseConfig) : AutoCloseable {

    private val dataSource = HikariDataSource(HikariConfig().apply {
        jdbcUrl = config.jdbcUrl
        driverClassName = "com.microsoft.sqlserver.jdbc.SQLServerDriver"
        (config.credentials as? DatabaseConfig.Credentials.SqlPassword)?.let {
            username = it.user
            password = it.password
        }
        poolName = "db"
        maximumPoolSize = 3
        // Sin conexiones abiertas en reposo: una sesión abierta impide que la base se pause
        // y consume la cuota gratuita (100.000 vCore·s al mes).
        minimumIdle = 0
        idleTimeout = 60_000
        // No conectar al arrancar: la app escala desde 0 y no debe despertar la base en cada arranque
        initializationFailTimeout = -1
        // Margen para que la base se reanude tras la pausa automática
        connectionTimeout = 120_000
    })

    val database: Database = Database.connect(dataSource)

    /** Hace una consulta trivial. Despierta la base si estaba pausada. */
    fun ping(): Boolean = transaction(database) {
        exec("SELECT 1") { rs -> rs.next() && rs.getInt(1) == 1 } ?: false
    }

    override fun close() = dataSource.close()
}
