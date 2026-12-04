package io.github.asteriskdevv.bloodmap.helpers

import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.JsonWriter
import java.time.Instant

class InstantTypeAdapter : TypeAdapter<Instant>() {
    override fun write(out: JsonWriter, value: Instant?) {
        if(value == null) {
            out.nullValue()
            return
        }

        out.value(value.toString())
    }

    override fun read(`in`: JsonReader): Instant? {
        if(`in`.peek() == JsonToken.NULL) {
            `in`.nextNull()
            return null
        } else return Instant.parse(`in`.nextString())
    }
}