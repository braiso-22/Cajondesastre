package com.braiso_22.cajondesastre.game

/**
 * Un número que se calcula en el contexto del turno (el `INumber` del vídeo).
 * Hoy solo hay valores fijos y su composición; los que dependan del actor o del azar se añaden aquí.
 */
sealed interface Amount {
    fun evaluate(turn: Turn): Int
}

data class Fixed(val value: Int) : Amount {
    override fun evaluate(turn: Turn): Int = value
}

data class Sum(val parts: List<Amount>) : Amount {
    constructor(vararg parts: Amount) : this(parts.toList())

    override fun evaluate(turn: Turn): Int = parts.sumOf { it.evaluate(turn) }
}

data class Times(val amount: Amount, val factor: Int) : Amount {
    override fun evaluate(turn: Turn): Int = amount.evaluate(turn) * factor
}
