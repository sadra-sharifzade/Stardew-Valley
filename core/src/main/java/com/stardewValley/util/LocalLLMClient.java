package com.stardewValley.util;

import okhttp3.*;

import java.io.IOException;

public class LocalLLMClient {
    private static final String API_URL = "http://localhost:11434/api/generate";

    public static String getAIResponse(String prompt) throws IOException {
        OkHttpClient client = new OkHttpClient();

        MediaType JSON = MediaType.get("application/json; charset=utf-8");
        String jsonBody = String.format(
            "{\"model\": \"mistral\", \"prompt\": \"%s\", \"stream\": false}",
            prompt
        );
        RequestBody body = RequestBody.create(jsonBody, JSON);

        Request request = new Request.Builder()
            .url(API_URL)
            .post(body)
            .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);
            return response.body().string(); // Parse JSON response
        }
    }
}
