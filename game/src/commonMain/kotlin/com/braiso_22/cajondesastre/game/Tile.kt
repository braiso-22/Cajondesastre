package com.braiso_22.cajondesastre.game

/** Terreno de una casilla. La puerta existe desde ya para poder derivar las rooms más adelante. */
enum class Tile(val isWalkable: Boolean) {
    Ground(isWalkable = true),
    Wall(isWalkable = false),
    Door(isWalkable = true),
}
