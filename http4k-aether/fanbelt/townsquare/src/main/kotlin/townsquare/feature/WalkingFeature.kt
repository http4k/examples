package townsquare.feature

import org.http4k.fanbelt.bus.Subscription
import org.http4k.fanbelt.feature.Allowed
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Denied
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.feature.Rejected
import org.http4k.fanbelt.state.topic
import townsquare.domain.Actor
import townsquare.domain.Direction
import townsquare.domain.NEARBY_WITHIN
import townsquare.domain.TownMap
import townsquare.domain.ViewerId
import townsquare.domain.stepField
import townsquare.domain.tileOf
import townsquare.store.TownsquareTables
import java.time.Clock

class WalkingFeature(map: TownMap, clock: Clock) : Feature<Walking, Actor>({ tables -> Walking(TownsquareTables(tables), map, clock) }) {
    val positions by state { walking -> walking.positions() }

    val square by derived { ctx ->
        val held = ctx.domain.stillHeld(ctx.read(positions))
        held.forEach { ctx.stale(at = it.expiresAt) }
        held
    }

    val nearby by derived { ctx, person: ViewerId ->
        val standing = ctx.read(square)
        val mine = standing.tileOf(person)
        if (mine == null) emptySet() else standing.filter { it.person != person && it.id.distanceTo(mine) <= NEARBY_WITHIN }.map { it.person }.toSet()
    }

    val here by presence(ViewerId)

    val person by rule { _, actor -> if (actor is Actor.Person) Allowed(actor) else Denied }

    val arrive by operation(person) { walking, _, person ->
        walking.place(person.id)
        Changes.of(positions.topic())
    }

    val step by operation(person) { walking, _, direction: Direction, person ->
        val from = walking.positionOf(person.id) ?: return@operation Rejected(stepField, "You are not standing anywhere")
        val to = from.id.next(direction)?.takeIf(walking::isOpen) ?: return@operation Rejected(stepField, "There is a wall that way")
        if (walking.at(to) != null) return@operation Rejected(stepField, "Someone is already on $to")
        walking.move(from, to)
        Changes.of(positions.topic())
    }

    val leave by operation(person) { walking, _, person ->
        walking.leave(person.id)
        Changes.of(positions.topic())
    }

    val walk by visit(person) { scope, actor, person ->
        scope.execute(arrive, actor, Unit)
        val joined = scope.join(here, person.id)
        Subscription {
            joined.close()
            if (person.id !in scope.read(here).keys) scope.execute(leave, actor, Unit)
        }
    }
}
