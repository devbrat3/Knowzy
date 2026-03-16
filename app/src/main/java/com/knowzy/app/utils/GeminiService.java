package com.knowzy.app.utils;

import com.knowzy.app.BuildConfig;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class GeminiService {

    private static final String API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=";

    private static final MediaType JSON =
            MediaType.parse("application/json");

    private static final OkHttpClient client =
            new OkHttpClient.Builder()
                    .connectTimeout(20, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(20, TimeUnit.SECONDS)
                    .retryOnConnectionFailure(true)
                    .build();

    public static void sendPrompt(String prompt, AIResponseCallback callback) {

        try {

            JSONObject textPart = new JSONObject();
            textPart.put("text", prompt);

            JSONArray parts = new JSONArray();
            parts.put(textPart);

            JSONObject content = new JSONObject();
            content.put("parts", parts);

            JSONArray contents = new JSONArray();
            contents.put(content);

            JSONObject bodyJson = new JSONObject();
            bodyJson.put("contents", contents);

            RequestBody body =
                    RequestBody.create(bodyJson.toString(), JSON);

            Request request = new Request.Builder()
                    .url(API_URL + BuildConfig.GEMINI_API_KEY)
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .build();

            client.newCall(request).enqueue(new Callback() {

                @Override
                public void onFailure(Call call, IOException e) {

                    callback.onError(e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) {

                    try {

                        if (!response.isSuccessful() || response.body() == null) {

                            callback.onError("API Error: " + response.code());
                            return;
                        }

                        String res = response.body().string();

                        JSONObject json = new JSONObject(res);

                        JSONArray candidates = json.optJSONArray("candidates");

                        if (candidates == null || candidates.length() == 0) {

                            callback.onError("Empty AI response");
                            return;
                        }

                        JSONObject content =
                                candidates.getJSONObject(0)
                                        .getJSONObject("content");

                        JSONArray parts =
                                content.getJSONArray("parts");

                        String text =
                                parts.getJSONObject(0)
                                        .optString("text", "");

                        if (text.isEmpty()) {

                            callback.onError("AI returned empty text");
                            return;
                        }

                        callback.onSuccess(text.trim());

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