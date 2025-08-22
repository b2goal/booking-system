package com.jitsu.booking.util.json;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.sql.Date;

public class SqlDateAdapter extends TypeAdapter<Date> {
    @Override
    public void write(JsonWriter out, Date value) throws IOException {
        if (value == null) {
            out.nullValue();
        } else {
            out.value(value.toString());
        }
    }

    @Override
    public Date read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }
        String str = in.nextString();
        try {
            // Date.valueOf can parse the format from Date.toString() (yyyy-MM-dd)
            return Date.valueOf(str);
        } catch (IllegalArgumentException e) {
            throw new IOException("Failed to parse SQL Date: " + str, e);
        }
    }
}
