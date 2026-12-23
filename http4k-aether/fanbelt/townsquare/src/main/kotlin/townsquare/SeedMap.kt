package townsquare

import townsquare.domain.TownMap
import townsquare.domain.ZoneName

val SEED_MAP = TownMap.parse(
    "######################",
    "#bbbbbb#......#cccccc#",
    "#bbbbbb#......#cccccc#",
    "#bbbbbb#..SS..#cccccc#",
    "###.####......####.###",
    "#....................#",
    "#.......aaaaaa.......#",
    "#.......aaaaaa.......#",
    "#.......aaaaaa.......#",
    "#....................#",
    "######################",
    zones = mapOf('a' to ZoneName.of("The fountain"), 'b' to ZoneName.of("Library"), 'c' to ZoneName.of("Meeting room")),
)
