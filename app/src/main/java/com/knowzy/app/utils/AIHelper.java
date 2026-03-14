package com.knowzy.app.utils;

public class AIHelper {

    /*
     * =========================
     * SUMMARY GENERATION
     * =========================
     */

    public static String generateSummary(String text) {

        if (text == null || text.trim().isEmpty()) {
            return "No text detected.";
        }

        // Remove line breaks
        text = text.replace("\n", " ").trim();

        // Split sentences
        String[] sentences = text.split("\\.");

        StringBuilder summary = new StringBuilder();

        int count = 0;

        for (String sentence : sentences) {

            if (sentence.trim().length() > 20) {

                summary.append("• ")
                        .append(sentence.trim())
                        .append(".\n");

                count++;

                if (count >= 3) break; // take first 3 meaningful sentences
            }
        }

        if (summary.length() == 0) {
            return text.length() > 200 ? text.substring(0,200) + "..." : text;
        }

        return summary.toString();
    }


    /*
     * =========================
     * EXPLANATION GENERATION
     * =========================
     */

    public static String generateExplanation(String question) {

        if (question == null || question.trim().isEmpty()) {
            return "No question detected.";
        }

        question = question.trim();

        return "Explanation:\n\n"
                + "The question appears to be about:\n\n"
                + question
                + "\n\nKey Idea:\n"
                + "This topic involves understanding the concept behind the question."
                + "\n\nOnce Grok AI integration is enabled, a detailed step-by-step explanation will appear here.";
    }


    /*
     * =========================
     * FUTURE GROK API HOOK
     * =========================
     *
     * Later we will replace the logic above with:
     *
     * - HTTP request to Grok API
     * - Send scanned text
     * - Receive AI summary/explanation
     *
     * Activities will NOT need to change.
     */

}