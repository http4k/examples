package townsquare.domain

import dev.forkhandles.values.StringValue
import dev.forkhandles.values.UUIDValue
import dev.forkhandles.values.UUIDValueFactory
import dev.forkhandles.values.ValueFactory
import dev.forkhandles.values.and
import dev.forkhandles.values.length
import dev.forkhandles.values.notBlank
import org.http4k.fanbelt.input.FieldName
import org.http4k.fanbelt.store.Identified
import java.util.UUID

class ZoneName private constructor(value: String) : StringValue(value) {
    companion object : ValueFactory<ZoneName, String>(::ZoneName, (1..40).length and notBlank(), String::trim)
}

class LineId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<LineId>(::LineId)
}

class LineText private constructor(value: String) : StringValue(value) {
    companion object : ValueFactory<LineText, String>(::LineText, (1..280).length, String::trim)
}

data class Line(override val id: LineId, val zone: ZoneName, val by: ViewerId, val text: LineText) : Identified<LineId>

data class Hearing(val zone: ZoneName?, val lines: List<Line>)

data class Scene(val standing: List<Position>, val hearing: Hearing)

val lineField = FieldName.of("line")
