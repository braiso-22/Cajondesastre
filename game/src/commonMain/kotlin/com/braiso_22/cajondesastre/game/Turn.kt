package com.braiso_22.cajondesastre.game

/** Contexto de una acción: en qué mundo estamos y quién actúa. */
data class Turn(val floor: Floor, val actor: EntityId) {
    /**
     * La única forma de ejecutar una acción desde fuera del dominio. Aquí viven las reglas que valen para cualquier
     * acción. Una acción inválida es un comando incorrecto: se rechaza con una excepción y no produce eventos.
     */
    fun execute(action: Action): Floor {
        val crawler = requireNotNull(floor.crawler(actor)) { "Actor $actor is not on this floor" }
        require(action in crawler.actions) { "$action is not in the repertoire of $actor" }
        return action.execute(this)
    }
}
