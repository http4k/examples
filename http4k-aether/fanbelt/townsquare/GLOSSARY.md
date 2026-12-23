# Townsquare

A place on the web where people walk a tile map, see who is near them and talk in zones.

## Language

**Space**:
One town square, with its own map, people and lines. Each space is a tenant.
_Avoid_: Room, world, town

**Map**:
The grid of tiles that a space is laid out on.
_Avoid_: Level, floor plan

**Tile**:
One square of the map, where at most one person stands.
_Avoid_: Cell, square

**Wall**:
A tile that nobody can stand on.

**Spawn tile**:
A tile where a person appears when they arrive.
_Avoid_: Start, entrance

**Zone**:
A named area of tiles whose people share one chat.
_Avoid_: Room, area

**Step**:
A move of one tile, up, down, left or right.
_Avoid_: Move, walk

**Nearby**:
Within 2 tiles of a person, diagonals included.
_Avoid_: Close, in range

**Line**:
One thing said in a zone.
_Avoid_: Message, post

**Position**:
The tile where a person stands, held until they leave or it lapses.
_Avoid_: Location, place, seat
