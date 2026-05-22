package com.grouptalk.chat;

import androidx.annotation.NonNull;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Query;

public class GeminiService {

    // TODO: Replace with your actual Gemini API key
    private static final String API_KEY = "YOUR_GEMINI_API_KEY";
    private static final String BASE_URL = "https://generativelanguage.googleapis.com/";

    public interface GeminiApi {
        @POST("v1/models/gemini-2.0-flash:generateContent")
        Call<com.google.gson.JsonObject> generateContent(
            @Query("key") String apiKey,
            @Body com.google.gson.JsonObject body
        );
    }

    private final GeminiApi api;

    public GeminiService() {
        Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build();
        api = retrofit.create(GeminiApi.class);
    }

    public interface AiCallback {
        void onSuccess(String result);
        void onError(String error);
    }

    public void generateResponse(String prompt, AiCallback callback) {
        String formattedPrompt = "question: " + prompt +
            "\n\nRespond ONLY in the following JSON format:\n" +
            "{\"request\": \"question\", \"result\": \"<short explanation>\"}";

        JsonObject part = new JsonObject();
        part.addProperty("text", formattedPrompt);
        JsonArray parts = new JsonArray();
        parts.add(part);
        JsonObject content = new JsonObject();
        content.add("parts", parts);
        JsonArray contents = new JsonArray();
        contents.add(content);
        JsonObject body = new JsonObject();
        body.add("contents", contents);

        api.generateContent(API_KEY, body).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                try {
                    if (!response.isSuccessful() || response.body() == null) {
                        callback.onError("AI request failed: " + response.code());
                        return;
                    }
                    String rawText = response.body()
                        .getAsJsonArray("candidates").get(0).getAsJsonObject()
                        .getAsJsonObject("content")
                        .getAsJsonArray("parts").get(0).getAsJsonObject()
                        .get("text").getAsString();

                    // Strip markdown code fences if present
                    rawText = rawText.replaceAll("(?i)```json", "").replace("```", "").trim();

                    com.google.gson.JsonObject parsed = com.google.gson.JsonParser.parseString(rawText).getAsJsonObject();
                    callback.onSuccess(parsed.get("result").getAsString());
                } catch (Exception e) {
                    callback.onError("Failed to parse AI response: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }
}
