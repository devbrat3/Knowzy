package com.knowzy.app.utils;

public class AIHelper {

    private static final int MAX_INPUT_LENGTH = 3500;

    public static void generateSummary(String text, AIResponseCallback callback) {

        if (text == null || text.trim().isEmpty()) {
            callback.onSuccess("No text detected.");
            return;
        }

        final String sanitizedText = sanitize(text);

        String prompt =
                "Summarize the following study material for a student. "
                        + "Keep it short, clear, and in bullet points.\n\n"
                        + sanitizedText;

        GeminiService.sendPrompt(prompt, new AIResponseCallback() {

            @Override
            public void onSuccess(String result) {

                if (result != null && !result.trim().isEmpty()) {
                    callback.onSuccess(result.trim());
                } else {
                    callback.onSuccess(generateOfflineSummary(sanitizedText));
                }
            }

            @Override
            public void onError(String error) {

                callback.onSuccess(generateOfflineSummary(sanitizedText));
            }
        });
    }

    public static void generateExplanation(String question, AIResponseCallback callback) {

        if (question == null || question.trim().isEmpty()) {
            callback.onSuccess("No question detected.");
            return;
        }

        final String sanitizedQuestion = sanitize(question);

        String prompt =
                "Explain this question step-by-step in simple language for a student:\n\n"
                        + sanitizedQuestion;

        GeminiService.sendPrompt(prompt, new AIResponseCallback() {

            @Override
            public void onSuccess(String result) {

                if (result != null && !result.trim().isEmpty()) {
                    callback.onSuccess(result.trim());
                } else {
                    callback.onSuccess(generateOfflineExplanation(sanitizedQuestion));
                }
            }

            @Override
            public void onError(String error) {

                callback.onSuccess(generateOfflineExplanation(sanitizedQuestion));
            }
        });
    }

    private static String sanitize(String text) {

        text = text.replace("\n", " ")
                .replaceAll("\\s+", " ")
                .trim();

        if (text.length() > MAX_INPUT_LENGTH) {
            text = text.substring(0, MAX_INPUT_LENGTH);
        }

        return text;
    }

    private static String generateOfflineSummary(String text) {

        String[] sentences = text.split("\\.");

        StringBuilder summary = new StringBuilder();
        int count = 0;

        for (String sentence : sentences) {

            String s = sentence.trim();

            if (s.length() > 20) {

                summary.append("• ").append(s).append(".\n");

                count++;

                if (count >= 3) break;
            }
        }

        if (summary.length() == 0) {
            return text.length() > 200 ? text.substring(0, 200) + "..." : text;
        }

        return summary.toString();
    }

    private static String generateOfflineExplanation(String question) {

        return "Explanation:\n\n"
                + question
                + "\n\nKey Idea:\n"
                + "This topic requires understanding the core concept behind the question.";
    }
}