package com.issueflow.util;

import com.google.gson.*;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * GsonProvider – Single shared Gson instance with LocalDateTime support.
 * Use GsonProvider.get() in all servlets instead of new Gson().
 */
public class GsonProvider {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final Gson INSTANCE = new GsonBuilder()
        .registerTypeAdapter(LocalDateTime.class, new JsonSerializer<LocalDateTime>() {
            @Override
            public JsonElement serialize(LocalDateTime src, Type type, JsonSerializationContext ctx) {
                return src == null ? JsonNull.INSTANCE : new JsonPrimitive(src.format(FMT));
            }
        })
        .registerTypeAdapter(LocalDateTime.class, new JsonDeserializer<LocalDateTime>() {
            @Override
            public LocalDateTime deserialize(JsonElement json, Type type, JsonDeserializationContext ctx)
                    throws JsonParseException {
                try {
                    return LocalDateTime.parse(json.getAsString(), FMT);
                } catch (Exception e) {
                    return null;
                }
            }
        })
        .serializeNulls()
        .create();

    public static Gson get() {
        return INSTANCE;
    }

    private GsonProvider() {}
}
