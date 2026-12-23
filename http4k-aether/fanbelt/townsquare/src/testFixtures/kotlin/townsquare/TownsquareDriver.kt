package townsquare

import org.http4k.fanbelt.testing.Verdict
import townsquare.domain.Direction
import townsquare.domain.Tile
import townsquare.domain.TownMap
import townsquare.domain.ZoneName
import java.time.Duration

val SQUARE = TownMap.parse(
    "#########",
    "#S.S.bbb#",
    "#aaa.bbb#",
    "#....bbb#",
    "#########",
    zones = mapOf('a' to ZoneName.of("Lounge"), 'b' to ZoneName.of("Library")),
)

interface TownsquareDriver {
    fun person(name: String): Person
    fun tick(by: Duration)
}

interface Person {
    val name: String
    fun arrives()
    fun leaves()
    fun steps(direction: Direction): Verdict
    fun standsOn(): Tile?
    fun sees(): Map<String, Tile>
    fun seesNearby(): Set<String>
    fun says(text: String): Verdict
    fun hears(): List<LineHeard>
    fun standsIn(): String?
}

data class LineHeard(val by: String, val text: String)
