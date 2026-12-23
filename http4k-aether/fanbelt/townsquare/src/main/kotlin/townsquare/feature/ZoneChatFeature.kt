package townsquare.feature

import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.feature.Rejected
import org.http4k.fanbelt.feature.check
import org.http4k.fanbelt.feature.orElse
import townsquare.domain.Actor
import townsquare.domain.Hearing
import townsquare.domain.LineText
import townsquare.domain.Scene
import townsquare.domain.TownMap
import townsquare.domain.ViewerId
import townsquare.domain.ZoneName
import townsquare.domain.lineField
import townsquare.domain.tileOf
import townsquare.store.TownsquareTables
import java.time.Clock
import java.util.Random

class ZoneChatFeature(walking: WalkingFeature, map: TownMap, clock: Clock, random: Random) :
    Feature<ZoneChat, Actor>({ tables -> TownsquareTables(tables).let { ZoneChat(it, Walking(it, map, clock), map, random) } }) {

    val lines by state(ZoneName) { chat, zone -> chat.lines(zone) }

    val heard by derived { ctx, person: ViewerId ->
        val zone = ctx.read(walking.square).tileOf(person)?.let(map.zones::get)
        Hearing(zone, if (zone == null) emptyList() else ctx.read(lines, zone))
    }

    val scene by derived { ctx, person: ViewerId -> Scene(ctx.read(walking.square), ctx.read(heard, person)) }

    val say by operation(walking.person) { chat, _, said: String, person ->
        val text = lineField.check(LineText, said, "Say something first").orElse { return@operation it }
        val zone = chat.zoneOf(person.id) ?: return@operation Rejected(lineField, "Stand in a zone to talk")
        chat.say(zone, person.id, text)
        Changes.of(lines.topic(zone))
    }
}
