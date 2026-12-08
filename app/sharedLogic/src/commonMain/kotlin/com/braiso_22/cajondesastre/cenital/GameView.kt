package com.braiso_22.cajondesastre.cenital

import kotlin.js.JsExport

/*
 * Read model para la UI: datos planos y exportables a JS. No exponen tipos del dominio (value classes y sealed
 * no se pueden exportar), así que la UI nunca puede saltarse la capa de aplicación.
 */

@JsExport
class GameView(
    val width: Int,
    val height: Int,
    /** Por filas: `tiles[y * width + x]`. */
    val tiles: Array<TileView>,
    val crawlers: Array<CrawlerView>,
    val player: CrawlerView?,
    val abilities: Array<AbilityView>,
    /** Entradas del log de la partida, de la más reciente a la más antigua. */
    val log: Array<LogLineView>,
    /** Árbol de versiones en orden de recorrido (padre antes que hijos), listo para pintar con sangría. */
    val tree: Array<TreeNodeView>,
    val version: Int,
    val isOver: Boolean,
    val isWon: Boolean,
    /** El último comando rechazado, o null. */
    val error: String?,
)

@JsExport
class TileView(val x: Int, val y: Int, val kind: String)

@JsExport
class CrawlerView(
    val id: Int,
    val name: String,
    val kind: String,
    val faction: String,
    val x: Int,
    val y: Int,
    val health: Int,
    val maxHealth: Int,
    val isPlayer: Boolean,
    /** Ha recibido un golpe en la última jugada. */
    val wasHit: Boolean,
)

@JsExport
class AbilityView(val name: String, val tags: Array<String>, val direction: String?)

@JsExport
class LogLineView(val version: Int, val title: String, val lines: Array<String>)

@JsExport
class TreeNodeView(
    val version: Int,
    val depth: Int,
    val label: String,
    val isCurrent: Boolean,
    /** Está en el camino de la raíz al nodo actual: la historia vigente. */
    val isActive: Boolean,
)
