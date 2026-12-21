package com.braiso_22.cajondesastre.db

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

/**
 * Configuración de Azure SQL Database, leída de variables de entorno.
 *
 * - `DB_SERVER`: host del servidor, p. ej. `cajondesastre-sql.database.windows.net`.
 * - `DB_NAME`: nombre de la base.
 * - `DB_AUTH` (opcional): método de autenticación de Entra ID de mssql-jdbc. Por defecto
 *   `ActiveDirectoryDefault` (en local usa tu `az login`); en la Container App se pone
 *   `ActiveDirectoryManagedIdentity`. No hay usuario/contraseña: el servidor solo acepta Entra ID.
 */
data class DatabaseConfig(
    val server: String,
    val name: String,
    val authentication: String = "ActiveDirectoryDefault",
) {
    val jdbcUrl: String
        get() = "jdbc:sqlserver://$server:1433;database=$name;encrypt=true;trustServerCertificate=false;" +
            "hostNameInCertificate=*.database.windows.net;authentication=$authentication;" +
            // La base se pausa sola (oferta free): reanudarla tarda hasta ~1 min
            "loginTimeout=90"

    companion object {
        /** `null` si no hay base configurada (tests, desarrollo sin base). */
        fun fromEnv(env: (String) -> String? = System::getenv): DatabaseConfig? {
            val server = env("DB_SERVER")?.takeIf { it.isNotBlank() } ?: return null
            val name = env("DB_NAME")?.takeIf { it.isNotBlank() } ?: return null
            val auth = env("DB_AUTH")?.takeIf { it.isNotBlank() } ?: "ActiveDirectoryDefault"
            return DatabaseConfig(server, name, auth)
        }
    }
}

/** Base de datos de la app: Exposed sobre un pool de Hikari. */
class AppDatabase(config: DatabaseConfig) : AutoCloseable {

    private val dataSource = HikariDataSource(HikariConfig().apply {
        jdbcUrl = config.jdbcUrl
        driverClassName = "com.microsoft.sqlserver.jdbc.SQLServerDriver"
        poolName = "azure-sql"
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
