package com.pbg.ruts;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

public class JsonUtil {
    private static final Gson GSON = new GsonBuilder().serializeNulls().create();

    public static String stringify(Object o) { return GSON.toJson(o); }

    public static JsonObject message(String msg) {
        JsonObject j = new JsonObject(); j.addProperty("message", msg); return j;
    }

    public static JsonObject error(String code, String message) {
        JsonObject j = new JsonObject();
        j.addProperty("error", code);
        j.addProperty("message", message);
        return j;
    }
}
