package com.jitsu.booking.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.jitsu.booking.util.json.LocalDateAdapter;
import com.jitsu.booking.util.json.LocalDateTimeAdapter;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class GsonUtil {

    private static final Gson gson = createGson();

    private static Gson createGson() {
        return new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
    }

    public static Gson getGson() {
        return gson;
    }
}
