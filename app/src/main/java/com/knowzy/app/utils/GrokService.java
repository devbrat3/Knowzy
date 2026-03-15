package com.knowzy.app.utils;

import okhttp3.*;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

public class GrokService {

    private static final String API_KEY = "YOUR_GROK_API_KEY";
    private static final String API_URL = "https://api.x.ai/v1/chat/completions";

    public static void sendPrompt(String prompt, AIResponseCallback callback) {

        OkHttpClient client = new OkHttpClient();

        try {

            JSONObject json = new JSONObject();

            json.put("model", "grok-2");

            JSONArray messages = new JSONArray();

            JSONObject userMessage = new JSONObject();
            userMessage.put("role", "user");
            userMessage.put("content", prompt);

            messages.put(userMessage);

            json.put("messages", messages);

            RequestBody body = RequestBody.create(
                    json.toString(),
                    MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(API_URL)
                    .post(body)
                    .addHeader("Authorization", "Bearer " + API_KEY)
                    .build();

            client.newCall(request).enqueue(new Callback() {

                @Override
                public void onFailure(Call call, IOException e) {
                    callback.onError(e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {

                    if (!response.isSuccessful()) {
                        callback.onError("API error");
                        return;
                    }

                    try {

                        String responseBody = response.body().string();

                        JSONObject json = new JSONObject(responseBody);

                        String text =
                                json.getJSONArray("choices")
                                        .getJSONObject(0)
                                        .getJSONObject("message")
                                        .getString("content");

                        callback.onSuccess(text);

                    } catch (Exception e) {
                        callback.onError(e.getMessage());
                    }
                }
            });

        } catch (Exception e) {
            callback.onError(e.getMessage());
        }
    }
}