package com.knowzy.app.utils;

public class AIHelper {

    /*
     * =========================
     * SUMMARY GENERATION
     * =========================
     */

    public static void generateSummary(String text, AIResponseCallback callback) {

        if (text == null || text.trim().isEmpty()) {
            callback.onSuccess("No text detected.");
            return;
        }

        String prompt =
                "Summarize the following study material clearly for a student:\n\n" + text;

        GrokService.sendPrompt(prompt, new AIResponseCallback() {

            @Override
            public void onSuccess(String result) {
                callback.onSuccess(result);
            }

            @Override
            public void onError(String error) {

                // Fallback to offline summary
                callback.onSuccess(generateOfflineSummary(text));
            }
        });
    }


    /*
     * =========================
     * EXPLANATION GENERATION
     * =========================
     */

    public static void generateExplanation(String question, AIResponseCallback callback) {

        if (question == null || question.trim().isEmpty()) {
            callback.onSuccess("No question detected.");
            return;
        }

        String prompt =
                "Explain the following question clearly for a student:\n\n" + question;

        GrokService.sendPrompt(prompt, new AIResponseCallback() {

            @Override
            public void onSuccess(String result) {
                callback.onSuccess(result);
            }

            @Override
            public void onError(String error) {

                // Fallback explanation
                callback.onSuccess(generateOfflineExplanation(question));
            }
        });
    }


    /*
     * =========================
     * OFFLINE SUMMARY
     * =========================
     */

    private static String generateOfflineSummary(String text) {

        text = text.replace("\n", " ").trim();

        String[] sentences = text.split("\\.");

        StringBuilder summary = new StringBuilder();

        int count = 0;

        for (String sentence : sentences) {

            if (sentence.trim().length() > 20) {

                summary.append("• ")
                        .append(sentence.trim())
                        .append(".\n");

                count++;

                if (count >= 3) break;
            }
        }

        if (summary.length() == 0) {
            return text.length() > 200 ? text.substring(0,200) + "..." : text;
        }

        return summary.toString();
    }


    /*
     * =========================
     * OFFLINE EXPLANATION
     * =========================
     */

    private static String generateOfflineExplanation(String question){

        return "Explanation:\n\n"
                + "The question appears to be about:\n\n"
                + question
                + "\n\nKey Idea:\n"
                + "This topic involves understanding the concept behind the question.";
    }
}