package townsquare.store

import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.invoke
import townsquare.domain.Position
import townsquare.domain.Tile

class TownsquareTables(tables: Tables) {
    val positions = tables<Tile, Position>(POSITIONS)

    companion object {
        val POSITIONS = TableName.of("positions")
    }
}
