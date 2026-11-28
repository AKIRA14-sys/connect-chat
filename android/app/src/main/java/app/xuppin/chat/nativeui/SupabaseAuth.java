package app.xuppin.chat.nativeui;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Stage 6 – Simple pure-Java helper to call Supabase Auth.
 * Uses the official Supabase REST API (no Kotlin required yet).
 */
public final class SupabaseAuth {

    public static class AuthResult {
        public final boolean success;
        public final String message;
        public final String accessToken;
        public final String userId;
        public final String email;

        public AuthResult(boolean success, String message, String accessToken, String userId, String email) {
            this.success = success;
            this.message = message;
            this.accessToken = accessToken;
            this.userId = userId;
            this.email = email;
        }
    }

    /**
     * Sign in with email + password using Supabase Auth REST API.
     * Must be called from a background thread.
     */
    public static AuthResult signInWithPassword(String email, String password) {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(SupabaseConfig.SUPABASE_URL + "/auth/v1/token?grant_type=password");
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("apikey", SupabaseConfig.SUPABASE_ANON_KEY);
            connection.setRequestProperty("Authorization", "Bearer " + SupabaseConfig.SUPABASE_ANON_KEY);

            JSONObject body = new JSONObject();
            body.put("email", email);
            body.put("password", password);

            byte[] payload = body.toString().getBytes(StandardCharsets.UTF_8);
            connection.setFixedLengthStreamingMode(payload.length);

            OutputStream os = connection.getOutputStream();
            os.write(payload);
            os.flush();
            os.close();

            int code = connection.getResponseCode();
            InputStream stream = (code >= 200 && code < 300)
                    ? connection.getInputStream()
                    : connection.getErrorStream();

            String response = readStream(stream);

            if (code >= 200 && code < 300) {
                JSONObject json = new JSONObject(response);
                String accessToken = json.optString("access_token", null);
                JSONObject user = json.optJSONObject("user");
                String userId = user != null ? user.optString("id", null) : null;
                String userEmail = user != null ? user.optString("email", email) : email;

                return new AuthResult(true, "Signed in successfully", accessToken, userId, userEmail);
            } else {
                String errorMessage = "Login failed";
                try {
                    JSONObject err = new JSONObject(response);
                    if (err.has("error_description")) {
                        errorMessage = err.getString("error_description");
                    } else if (err.has("msg")) {
                        errorMessage = err.getString("msg");
                    } else if (err.has("error")) {
                        errorMessage = err.getString("error");
                    } else if (err.has("message")) {
                        errorMessage = err.getString("message");
                    }
                } catch (Exception ignored) {
                    // keep default message
                }
                return new AuthResult(false, errorMessage, null, null, null);
            }
        } catch (Exception e) {
            return new AuthResult(false, "Network error: " + e.getMessage(), null, null, null);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static String readStream(InputStream stream) throws Exception {
        if (stream == null) return "";
        BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        reader.close();
        return sb.toString();
    }

    private SupabaseAuth() {
        // no instances
    }
}
