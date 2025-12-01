package com.example.smartfit.service;

import android.content.Context;
import android.util.Log;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * AI SERVICE - Handles communication with Gemini API
 *
 * Uses Google's Gemini 1.5 Flash (Free tier)
 * - 15 requests per minute
 * - 1 million tokens per day
 * - Perfect for fitness coaching
 */
public class AIService {

    private static final String TAG = "AIService";

    // Get your free API key from: https://makersuite.google.com/app/apikey
    private static final String GEMINI_API_KEY = "AIzaSyD1yh8oj8Vh8PX2i29fIzMObBD2EzcKfPM";
    private static final String GEMINI_API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + GEMINI_API_KEY;

    private final ExecutorService executorService;

    public AIService(Context context) {
        this.executorService = Executors.newSingleThreadExecutor();
    }

    /**
     * Ask AI Coach a question with user context
     *
     * @param question User's question
     * @param userContext User's fitness data (age, weight, height, gender)
     * @param workoutHistory Recent workout history
     * @param callback Response callback
     */
    public void askCoach(String question, String userContext, String workoutHistory, AICallback callback) {
        executorService.execute(() -> {
            try {
                // Build system prompt with user context
                String systemPrompt = buildSystemPrompt(userContext, workoutHistory);

                // Combine system prompt with user question
                String fullPrompt = systemPrompt + "\n\nUser Question: " + question;

                // Call Gemini API
                String response = callGeminiAPI(fullPrompt);

                // Parse response
                String aiResponse = parseGeminiResponse(response);

                // Return on main thread
                callback.onSuccess(aiResponse);

            } catch (Exception e) {
                Log.e(TAG, "Error calling AI API: " + e.getMessage(), e);
                callback.onError("Failed to get AI response. Please check your internet connection.");
            }
        });
    }

    /**
     * Build system prompt with user fitness data
     */
    private String buildSystemPrompt(String userContext, String workoutHistory) {
        return "You are a professional fitness coach assistant for SmartFit app. " +
                "Provide personalized, safe, and scientifically-backed fitness advice.\n\n" +
                "USER PROFILE:\n" + userContext + "\n\n" +
                "RECENT WORKOUTS:\n" + workoutHistory + "\n\n" +
                "Guidelines:\n" +
                "- Give specific, actionable advice\n" +
                "- Consider the user's profile when making recommendations\n" +
                "- Emphasize proper form and safety\n" +
                "- Suggest progressive overload when appropriate\n" +
                "- Keep responses concise (2-3 paragraphs)\n" +
                "- Use encouraging, supportive tone\n" +
                "- Include specific exercises, sets, reps when relevant";
    }

    /**
     * Call Gemini API with prompt
     */
    private String callGeminiAPI(String prompt) throws Exception {
        URL url = new URL(GEMINI_API_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(15000);

        // Build request body
        JSONObject requestBody = new JSONObject();
        JSONArray contents = new JSONArray();
        JSONObject content = new JSONObject();
        JSONArray parts = new JSONArray();
        JSONObject part = new JSONObject();

        part.put("text", prompt);
        parts.put(part);
        content.put("parts", parts);
        contents.put(content);
        requestBody.put("contents", contents);

        // Send request
        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = requestBody.toString().getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        // Read response
        int responseCode = conn.getResponseCode();
        Log.d(TAG, "API Response Code: " + responseCode);

        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String line;

            while ((line = in.readLine()) != null) {
                response.append(line);
            }
            in.close();

            return response.toString();
        } else {
            BufferedReader errorReader = new BufferedReader(
                    new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8));
            StringBuilder errorResponse = new StringBuilder();
            String line;

            while ((line = errorReader.readLine()) != null) {
                errorResponse.append(line);
            }
            errorReader.close();

            Log.e(TAG, "API Error Response: " + errorResponse.toString());
            throw new Exception("API returned error code: " + responseCode);
        }
    }

    /**
     * Parse Gemini API response to extract text
     */
    private String parseGeminiResponse(String jsonResponse) throws Exception {
        JSONObject json = new JSONObject(jsonResponse);
        JSONArray candidates = json.getJSONArray("candidates");

        if (candidates.length() > 0) {
            JSONObject candidate = candidates.getJSONObject(0);
            JSONObject content = candidate.getJSONObject("content");
            JSONArray parts = content.getJSONArray("parts");

            if (parts.length() > 0) {
                JSONObject part = parts.getJSONObject(0);
                return part.getString("text");
            }
        }

        throw new Exception("No response text found in API response");
    }

    /**
     * Callback interface for async responses
     */
    public interface AICallback {
        void onSuccess(String response);
        void onError(String error);
    }

    /**
     * Shutdown executor when done
     */
    public void shutdown() {
        executorService.shutdown();
    }
}