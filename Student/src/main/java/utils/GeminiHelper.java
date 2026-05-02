package utils;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

// Gemini API se baat karne ka utility class
public class GeminiHelper {

    private static final String API_KEY = "AIzaSyB3FqDFNbbkDm1AmBQrIXKPN__dVjhfD-g";
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + API_KEY;

    public static String askGemini(String question) {
        try {
            String prompt = "You are a helpful academic assistant for students. "
                + "Answer clearly and concisely. Use simple language. "
                + "If it's a math/science problem, show steps. "
                + "Question: " + question;

            // FIX: JSON body ko safely build karo
            String escapedPrompt = escapeJson(prompt);
            String requestBody = "{\"contents\":[{\"parts\":[{\"text\":\"" + escapedPrompt + "\"}]}]}";

            URL url = new URL(API_URL);
            HttpURLConnection http = (HttpURLConnection) url.openConnection();
            http.setRequestMethod("POST");
            http.setDoOutput(true);
            http.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            http.setConnectTimeout(10000);
            http.setReadTimeout(15000);

            try (OutputStream os = http.getOutputStream()) {
                os.write(requestBody.getBytes(StandardCharsets.UTF_8));
                os.flush();
            }

            int responseCode = http.getResponseCode();
            InputStream is = (responseCode == 200) ? http.getInputStream() : http.getErrorStream();

            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }

            String response = sb.toString();

            // FIX: Better text extraction - multiple end patterns handle karo
            String textKey = "\"text\":\"";
            int start = response.indexOf(textKey);
            if (start != -1) {
                start += textKey.length();
                // Find the closing quote (not escaped)
                int end = start;
                while (end < response.length()) {
                    char c = response.charAt(end);
                    if (c == '\\') {
                        end += 2; // skip escaped character
                    } else if (c == '"') {
                        break;
                    } else {
                        end++;
                    }
                }
                if (end < response.length()) {
                    String answer = response.substring(start, end);
                    answer = answer.replace("\\n", "\n")
                                   .replace("\\\"", "\"")
                                   .replace("\\\\", "\\")
                                   .replace("\\t", "\t");
                    return answer.trim();
                }
            }

            // FIX: Error response bhi log karo debug ke liye
            System.out.println("Gemini response parse failed. Code: " + responseCode);
            return "Abhi answer nahi de pa raha, thodi der baad try karo.";

        } catch (Exception e) {
            System.out.println("Gemini API error: " + e.getMessage());
            return "Network issue hai. Check karo internet connection.";
        }
    }

    // JSON mein special characters escape karna
    private static String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
}