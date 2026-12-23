package townsquare.feature

import dev.forkhandles.values.random
import org.http4k.fanbelt.store.eq
import townsquare.domain.Line
import townsquare.domain.LineId
import townsquare.domain.LineText
import townsquare.domain.TownMap
import townsquare.domain.ViewerId
import townsquare.domain.ZoneName
import townsquare.store.TownsquareTables
import java.util.Random

class ZoneChat(private val tables: TownsquareTables, private val walking: Walking, private val map: TownMap, private val random: Random) {
    fun lines(zone: ZoneName) = tables.lines.page(Line::zone eq zone).items

    fun zoneOf(person: ViewerId) = walking.positionOf(person)?.let { map.zones[it.id] }

    fun say(zone: ZoneName, by: ViewerId, text: LineText) = tables.lines.insert(Line(LineId.random(random), zone, by, text))
}
