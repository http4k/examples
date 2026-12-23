package townsquare.web

import org.http4k.lens.Path
import townsquare.domain.Direction

val direction = Path.map { Direction.valueOf(it.uppercase()) }.of("direction")
