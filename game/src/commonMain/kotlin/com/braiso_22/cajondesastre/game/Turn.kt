package com.braiso_22.cajondesastre.game

/** Contexto de una acción: en qué mundo estamos y quién actúa. */
data class Turn(val floor: Floor, val actor: EntityId)
