package com.knowzy.app.utils;

public class AIHelper {

    private static final int MAX_INPUT_LENGTH = 3500;
    private static final int MIN_VALID_RESPONSE_LENGTH = 25;

    /*
     * =========================
     * PUBLIC APIs
     * =========================
     */

    public static void generateSummary(String text, AIResponseCallback callback) {

        if (isInvalid(text)) {
            callback.onSuccess("No text detected.");
            return;
        }

        final String input = sanitize(text);
        final String prompt = buildSummaryPrompt(input);

        GeminiService.sendPrompt(prompt, new AIResponseCallback() {

            @Override
            public void onSuccess(String result) {
                callback.onSuccess(processResult(result, input, true));
            }

            @Override
            public void onError(String error) {
                callback.onSuccess(generateOfflineSummary(input));
            }
        });
    }

    public static void generateExplanation(String question, AIResponseCallback callback) {

        if (isInvalid(question)) {
            callback.onSuccess("No question detected.");
            return;
        }

        final String input = sanitize(question);
        final String prompt = buildExplanationPrompt(input);

        GeminiService.sendPrompt(prompt, new AIResponseCallback() {

            @Override
            public void onSuccess(String result) {
                callback.onSuccess(processResult(result, input, false));
            }

            @Override
            public void onError(String error) {
                callback.onSuccess(generateOfflineExplanation(input));
            }
        });
    }

    /*
     * =========================
     * INPUT HANDLING
     * =========================
     */

    private static boolean isInvalid(String text) {
        return text == null || text.trim().isEmpty();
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

    /*
     * =========================
     * PROMPT BUILDERS
     * =========================
     */

    private static String buildSummaryPrompt(String text) {

        return "You are a helpful AI tutor.\n\n"
                + "Summarize the following content into:\n"
                + "• Bullet points\n"
                + "• Only key ideas\n"
                + "• Very simple language\n\n"
                + "Text:\n" + text;
    }

    private static String buildExplanationPrompt(String question) {

        return "You are an expert teacher.\n\n"
                + "Explain clearly step-by-step:\n"
                + "• Simple language\n"
                + "• Break into steps\n"
                + "• Add example if possible\n\n"
                + "Question:\n" + question;
    }

    /*
     * =========================
     * RESULT PROCESSING
     * =========================
     */

    private static String processResult(String result, String input, boolean isSummary) {

        if (!isValidResponse(result, input)) {
            return isSummary
                    ? generateOfflineSummary(input)
                    : generateOfflineExplanation(input);
        }

        result = result.trim();

        return isSummary
                ? formatSummary(result)
                : formatExplanation(result);
    }

    private static boolean isValidResponse(String result, String input) {

        if (result == null) return false;

        result = result.trim();

        return !(result.isEmpty()
                || result.length() < MIN_VALID_RESPONSE_LENGTH
                || result.equalsIgnoreCase(input)
                || similarity(result, input) > 0.9);
    }

    /*
     * =========================
     * FORMATTING
     * =========================
     */

    private static String formatSummary(String result) {

        // Already formatted
        if (result.contains("•")) return result;

        String[] parts = result.split("\\.");
        StringBuilder formatted = new StringBuilder();

        for (String part : parts) {

            String line = part.trim();

            if (line.length() > 15) {
                formatted.append("• ")
                        .append(line)
                        .append("\n");
            }
        }

        return formatted.length() > 0 ? formatted.toString() : result;
    }

    private static String formatExplanation(String result) {

        // Add structure if missing
        if (!result.contains("💡") && !result.contains("👉")) {

            return "📘 Explanation\n\n"
                    + result;
        }

        return result;
    }

    /*
     * =========================
     * OFFLINE FALLBACK
     * =========================
     */

    private static String generateOfflineSummary(String text) {

        String[] sentences = text.split("\\.");
        StringBuilder summary = new StringBuilder();
        int count = 0;

        for (String sentence : sentences) {

            String s = sentence.trim();

            if (s.length() > 20) {

                summary.append("• ")
                        .append(s)
                        .append(".\n");

                count++;

                if (count >= 3) break;
            }
        }

        if (summary.length() == 0) {
            return text.length() > 200
                    ? text.substring(0, 200) + "..."
                    : text;
        }

        return summary.toString();
    }

    private static String generateOfflineExplanation(String question) {

        return "📘 Explanation\n\n"
                + "👉 Question:\n"
                + question + "\n\n"
                + "💡 Key Idea:\n"
                + "Understand the core concept.\n\n"
                + "🧠 Tip:\n"
                + "Break it into smaller steps and solve.";
    }

    /*
     * =========================
     * SIMILARITY CHECK
     * =========================
     */

    private static double similarity(String a, String b) {

        a = a.toLowerCase();
        b = b.toLowerCase();

        int matches = 0;
        int length = Math.min(a.length(), b.length());

        for (int i = 0; i < length; i++) {
            if (a.charAt(i) == b.charAt(i)) {
                matches++;
            }
        }

        return (double) matches / length;
    }
}