package townsquare.view

import org.http4k.fanbelt.page.PageShell
import org.http4k.template.ViewModel
import townsquare.domain.Hearing
import townsquare.domain.Scene
import townsquare.domain.Tile
import townsquare.domain.TownMap
import townsquare.domain.Viewer
import townsquare.domain.ViewerId
import townsquare.domain.ZoneName
import kotlin.math.absoluteValue

data class SquareSignals(val line: String = "")

data class SquarePageView(val shell: PageShell) : ViewModel

data class Face(val name: String, val initials: String, val colour: String)

data class PersonMark(val id: ViewerId, val face: Face, val tile: Tile, val left: Double, val top: Double, val me: Boolean, val said: String?)

data class MapView(val columns: Int, val rows: Int, val ground: List<String>, val people: List<PersonMark>) : ViewModel

data class LineRow(val face: Face, val text: String)

data class ZoneView(val zone: String, val title: String, val style: String, val lines: List<LineRow>) : ViewModel

data class NearbyView(val people: List<Face>) : ViewModel

private val palette = listOf("#2f6f8f", "#9a3f5f", "#4f7f2f", "#7a4fa0", "#b0602a", "#2f8f7a")

fun face(person: ViewerId, me: ViewerId): Face {
    val name = Viewer(person).name
    val colour = if (person == me) "#ffcf5a" else palette[person.value.hashCode().absoluteValue % palette.size]
    return Face(name, name.split(" ").joinToString("") { it.take(1) }, colour)
}

fun ZoneName.style() = value.lowercase().replace(Regex("[^a-z]+"), "-").trim('-')

fun mapView(map: TownMap, scene: Scene, me: ViewerId): MapView {
    val lastSaid = scene.hearing.lines.associate { it.by to it.text.value }
    val ground = (0 until map.rows).flatMap { row ->
        (0 until map.columns).map { column ->
            val tile = Tile(column, row)
            when {
                tile !in map.open -> "wall"
                tile in map.spawns -> "spawn"
                else -> map.zones[tile]?.let { "zone-${it.style()}" } ?: "floor"
            }
        }
    }
    val people = scene.standing.map {
        PersonMark(
            it.person, face(it.person, me), it.id,
            (it.id.column + 0.5) * 100 / map.columns, (it.id.row + 0.5) * 100 / map.rows,
            it.person == me, lastSaid[it.person],
        )
    }
    return MapView(map.columns, map.rows, ground, people)
}

fun zoneView(hearing: Hearing, me: ViewerId) = when (val zone = hearing.zone) {
    null -> ZoneView("", "Out in the open", "open", emptyList())
    else -> ZoneView(zone.value, zone.value, zone.style(), hearing.lines.map { LineRow(face(it.by, me), it.text.value) })
}
