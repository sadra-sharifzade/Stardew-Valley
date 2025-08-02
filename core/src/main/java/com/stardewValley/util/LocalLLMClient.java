package com.stardewValley.util;

import com.google.gson.Gson;
import okhttp3.*;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LocalLLMClient {
    private static final String API_KEY = "API_KEY";
    private static final String API_URL = "https://openrouter.ai/api/v1/chat/completions";

    public static String getAIResponse(String prompt) throws IOException {
        OkHttpClient client = new OkHttpClient();

        MediaType JSON = MediaType.get("application/json; charset=utf-8");
        String jsonBody = String.format(
            "{\"model\": \"google/gemma-3n-e2b-it:free\", \"messages\": [{\"role\": \"user\", \"content\": \"%s\"}]}",
            prompt
        );
        RequestBody body = RequestBody.create(jsonBody, JSON);

        Request request = new Request.Builder()
            .url(API_URL)
            .post(body)
            .addHeader("Authorization", "Bearer " + API_KEY)
            .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);
            String bodyString = response.body().string();
            Matcher matcher = Pattern.compile("\"content\":\"(.+?)\"").matcher(bodyString);
            System.out.println(bodyString);
            matcher.find();
            return matcher.group(1);
        }
    }
}
