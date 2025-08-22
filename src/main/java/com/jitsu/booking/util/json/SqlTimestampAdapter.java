package com.jitsu.booking.util.json;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.sql.Timestamp;

public class SqlTimestampAdapter extends TypeAdapter<Timestamp> {
    @Override
    public void write(JsonWriter out, Timestamp value) throws IOException {
        if (value == null) {
            out.nullValue();
        } else {
            // Write in a format that valueOf can parse
            out.value(value.toString());
        }
    }

    @Override
    public Timestamp read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }
        String str = in.nextString();
        try {
            // Timestamp.valueOf can parse the format from Timestamp.toString()
            return Timestamp.valueOf(str);
        } catch (IllegalArgumentException e) {
            throw new IOException("Failed to parse Timestamp: " + str, e);
        }
    }
}
