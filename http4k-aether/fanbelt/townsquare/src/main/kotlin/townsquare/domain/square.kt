package townsquare.domain

import dev.forkhandles.values.StringValue
import dev.forkhandles.values.StringValueFactory
import dev.forkhandles.values.ofOrNull
import dev.forkhandles.values.regex
import org.http4k.fanbelt.input.FieldName
import org.http4k.fanbelt.store.Identified
import java.time.Duration
import java.time.Instant
import kotlin.math.abs
import kotlin.math.max

val STANDING_FOR: Duration = Duration.ofMinutes(30)

const val NEARBY_WITHIN = 2

class Tile private constructor(value: String) : StringValue(value) {
    val column get() = value.first() - 'A'
    val row get() = value.drop(1).toInt() - 1

    fun distanceTo(other: Tile) = max(abs(column - other.column), abs(row - other.row))

    fun next(direction: Direction) = Tile.ofOrNull(written(column + direction.columns, row + direction.rows))

    companion object : StringValueFactory<Tile>(::Tile, "[A-Z][1-9][0-9]?".regex)
}

fun Tile(column: Int, row: Int) = Tile.of(written(column, row))

private fun written(column: Int, row: Int) = "${'A' + column}${row + 1}"

enum class Direction(val columns: Int, val rows: Int) {
    NORTH(0, -1), SOUTH(0, 1), EAST(1, 0), WEST(-1, 0)
}

data class TownMap(
    val open: Set<Tile>,
    val spawns: List<Tile>,
    val zones: Map<Tile, ZoneName>,
    val columns: Int,
    val rows: Int
) {
    companion object {
        fun parse(vararg rows: String, zones: Map<Char, ZoneName> = emptyMap()): TownMap {
            val tiles = rows.flatMapIndexed { row, line -> line.mapIndexed { column, ground -> Tile(column, row) to ground } }
            return TownMap(
                tiles.filter { [_, ground] -> ground != '#' }.map { it.first }.toSet(),
                tiles.filter { [_, ground] -> ground == 'S' }.map { it.first },
                tiles.mapNotNull { [tile, ground] -> zones[ground]?.let { tile to it } }.toMap(),
                rows.maxOf { it.length },
                rows.size,
            )
        }
    }
}

data class Position(override val id: Tile, val person: ViewerId, val expiresAt: Instant) : Identified<Tile> {
    fun heldAt(now: Instant) = now < expiresAt
}

fun List<Position>.tileOf(person: ViewerId) = firstOrNull { it.person == person }?.id

val stepField = FieldName.of("step")

sealed interface Actor {
    data class Person(val id: ViewerId) : Actor
    data object System : Actor
}
