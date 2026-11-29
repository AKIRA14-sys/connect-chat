package app.xuppin.chat.nativeui;

import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public final class SupabaseOtpAuth {

    public static class Result {
        public final boolean success;
        public final String message;
        public final String accessToken;

        Result(boolean ok, String msg, String token) {
            success = ok;
            message = msg;
            accessToken = token;
        }
    }

    private static Result request(
            String path,
            String method,
            JSONObject body,
            String token) {

        HttpURLConnection c = null;

        try {
            URL url = new URL(
                SupabaseConfig.SUPABASE_URL + path
            );

            c = (HttpURLConnection) url.openConnection();
            c.setRequestMethod(method);
            c.setConnectTimeout(15000);
            c.setReadTimeout(15000);
            c.setDoOutput(true);

            c.setRequestProperty(
                "Content-Type", "application/json"
            );

            c.setRequestProperty(
                "apikey", SupabaseConfig.SUPABASE_ANON_KEY
            );

            c.setRequestProperty(
                "Authorization",
                "Bearer " + (
                    token == null
                        ? SupabaseConfig.SUPABASE_ANON_KEY
                        : token
                )
            );

            byte[] data = body.toString().getBytes(
                StandardCharsets.UTF_8
            );

            try (OutputStream out = c.getOutputStream()) {
                out.write(data);
            }

            int code = c.getResponseCode();

            InputStream stream = code >= 200 && code < 300
                ? c.getInputStream()
                : c.getErrorStream();

            StringBuilder response = new StringBuilder();

            if (stream != null) {
                try (BufferedReader reader =
                    new BufferedReader(
                        new InputStreamReader(
                            stream, StandardCharsets.UTF_8
                        )
                    )) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                }
            }

            if (code >= 200 && code < 300) {
                String access = null;

                if (response.length() > 0) {
                    JSONObject json = new JSONObject(
                        response.toString()
                    );
                    access = json.optString(
                        "access_token", null
                    );
                }

                return new Result(
                    true, "Request successful", access
                );
            }

            String message = "Supabase request failed.";

            try {
                JSONObject error = new JSONObject(
                    response.toString()
                );

                message = error.optString(
                    "msg",
                    error.optString(
                        "message",
                        error.optString(
                            "error_description", message
                        )
                    )
                );
            } catch (Exception ignored) {}

            return new Result(false, message, null);

        } catch (Exception e) {
            return new Result(
                false,
                "Network error. Check your connection.",
                null
            );

        } finally {
            if (c != null) c.disconnect();
        }
    }

    public static Result sendCode(String email) {
        JSONObject body = new JSONObject();

        try {
            body.put("email", email);
            body.put("create_user", true);
        } catch (Exception e) {
            return new Result(false, "Invalid request.", null);
        }

        return request(
            "/auth/v1/otp", "POST", body, null
        );
    }

    public static Result verifyCode(
            String email, String code) {

        JSONObject body = new JSONObject();

        try {
            body.put("email", email);
            body.put("token", code);
            body.put("type", "email");
        } catch (Exception e) {
            return new Result(false, "Invalid request.", null);
        }

        return request(
            "/auth/v1/verify", "POST", body, null
        );
    }

    public static Result setPassword(
            String accessToken, String password) {

        JSONObject body = new JSONObject();

        try {
            body.put("password", password);
        } catch (Exception e) {
            return new Result(false, "Invalid request.", null);
        }

        return request(
            "/auth/v1/user",
            "PUT",
            body,
            accessToken
        );
    }

    private SupabaseOtpAuth() {}
}
