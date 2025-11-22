package com.library.common.http;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.net.httpserver.HttpExchange;

public class JsonUtil {
    private static final Gson gson = new GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES).create();

    public static <T> T readJson(HttpExchange ex, Class<T> type) throws IOException {
        return gson.fromJson(new InputStreamReader(ex.getRequestBody()), type);
    }

    public static void sendResponse(HttpExchange ex, ApiResponse<?> res) throws IOException {
        String json = gson.toJson(res);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        ex.sendResponseHeaders(res.getStatus(), bytes.length);
        ex.getResponseBody().write(bytes);
        ex.getResponseBody().close();
    }

    public static void sendError(HttpExchange ex, String message, int status) throws IOException {
        ApiResponse<?> res = ApiResponse.error(message, status);
        sendResponse(ex, res);
    }
}