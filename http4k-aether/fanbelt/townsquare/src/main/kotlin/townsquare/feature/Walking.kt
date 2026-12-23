package townsquare.feature

import org.http4k.fanbelt.store.eq
import townsquare.domain.Position
import townsquare.domain.STANDING_FOR
import townsquare.domain.Tile
import townsquare.domain.TownMap
import townsquare.domain.ViewerId
import townsquare.store.TownsquareTables
import java.time.Clock

class Walking(private val tables: TownsquareTables, private val map: TownMap, private val clock: Clock) {
    fun positions() = tables.positions.page().items

    fun stillHeld(positions: List<Position>) = positions.filter { it.heldAt(clock.instant()) }

    fun place(person: ViewerId) = positionOf(person) ?: map.spawns.firstOrNull { at(it) == null }?.let { standOn(it, person) }

    fun isOpen(tile: Tile) = tile in map.open

    fun positionOf(person: ViewerId) = stillHeld(rowsOf(person)).firstOrNull()

    fun move(position: Position, to: Tile) {
        tables.positions.delete(position.id)
        standOn(to, position.person)
    }

    fun leave(person: ViewerId) = rowsOf(person).forEach { tables.positions.delete(it.id) }

    fun at(tile: Tile) = tables.positions.get(tile)?.takeIf { it.heldAt(clock.instant()) }

    private fun standOn(tile: Tile, person: ViewerId) {
        val position = Position(tile, person, clock.instant() + STANDING_FOR)
        if (tables.positions.get(tile) == null) tables.positions.insert(position) else tables.positions.update(tile) { position }
    }

    private fun rowsOf(person: ViewerId) = tables.positions.page(Position::person eq person).items
}
