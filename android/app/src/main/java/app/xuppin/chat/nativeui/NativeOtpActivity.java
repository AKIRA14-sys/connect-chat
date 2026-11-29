package app.xuppin.chat.nativeui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.*;
import android.view.View;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NativeOtpActivity extends Activity {

    private EditText emailField;
    private EditText codeField;
    private EditText passwordField;
    private TextView heading;
    private TextView description;
    private TextView status;
    private Button action;
    private Button resend;
    private ProgressBar progress;

    private String email = "";
    private String accessToken = "";
    private int stage = 0;

    private final ExecutorService executor =
        Executors.newSingleThreadExecutor();

    private final Handler handler =
        new Handler(Looper.getMainLooper());

    private int dp(int value) {
        return Math.round(
            value * getResources()
                .getDisplayMetrics().density
        );
    }

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(24), dp(40), dp(24), dp(30));
        root.setBackgroundColor(Color.rgb(11,18,32));

        TextView brand = new TextView(this);
        brand.setText("XUPPIN");
        brand.setTextSize(30);
        brand.setTextColor(Color.rgb(34,211,238));
        brand.setTypeface(null, Typeface.BOLD);
        root.addView(brand);

        heading = new TextView(this);
        heading.setTextSize(23);
        heading.setTextColor(Color.WHITE);
        heading.setPadding(0, dp(30), 0, dp(10));
        root.addView(heading);

        description = new TextView(this);
        description.setTextSize(14);
        description.setTextColor(Color.LTGRAY);
        description.setPadding(0, 0, 0, dp(20));
        root.addView(description);

        emailField = makeField("Email address",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        root.addView(emailField);

        codeField = makeField("Six-digit email code",
            InputType.TYPE_CLASS_NUMBER);
        root.addView(codeField);

        passwordField = makeField("Create password",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PASSWORD);
        root.addView(passwordField);

        progress = new ProgressBar(this);
        progress.setVisibility(View.GONE);
        root.addView(progress);

        status = new TextView(this);
        status.setTextColor(Color.rgb(103,232,249));
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, dp(12), 0, dp(12));
        root.addView(status);

        action = makeButton("Send verification code");
        root.addView(action);

        resend = makeButton("Resend code");
        root.addView(resend);

        action.setOnClickListener(v -> continueFlow());
        resend.setOnClickListener(v -> sendCode());

        setContentView(root);
        showStage(0);
    }

    private EditText makeField(String hint, int type) {
        EditText field = new EditText(this);
        field.setHint(hint);
        field.setSingleLine(true);
        field.setInputType(type);
        field.setTextColor(Color.WHITE);
        field.setHintTextColor(Color.GRAY);
        field.setTextSize(15);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.rgb(15,23,42));
        bg.setCornerRadius(dp(12));
        bg.setStroke(dp(1), Color.rgb(30,58,95));

        field.setBackground(bg);
        field.setPadding(dp(14), dp(12), dp(14), dp(12));

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);

        params.bottomMargin = dp(12);
        field.setLayoutParams(params);

        return field;
    }

    private Button makeButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.rgb(14,165,233));
        bg.setCornerRadius(dp(12));

        button.setBackground(bg);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, dp(50));

        params.bottomMargin = dp(10);
        button.setLayoutParams(params);

        return button;
    }

    private void showStage(int value) {
        stage = value;

        emailField.setVisibility(
            stage == 0 ? View.VISIBLE : View.GONE
        );

        codeField.setVisibility(
            stage == 1 ? View.VISIBLE : View.GONE
        );

        passwordField.setVisibility(
            stage == 2 ? View.VISIBLE : View.GONE
        );

        resend.setVisibility(
            stage == 1 ? View.VISIBLE : View.GONE
        );

        if (stage == 0) {
            heading.setText("Create your account");
            description.setText(
                "Enter your email to receive a six-digit code."
            );
            action.setText("Send verification code");

        } else if (stage == 1) {
            heading.setText("Verify your email");
            description.setText(
                "Enter the six-digit code sent to " + email
            );
            action.setText("Verify code");

        } else {
            heading.setText("Create your password");
            description.setText(
                "Your email has been verified."
            );
            action.setText("Finish registration");
        }

        status.setText("");
    }

    private void continueFlow() {
        if (stage == 0) {
            sendCode();
        } else if (stage == 1) {
            verifyCode();
        } else {
            savePassword();
        }
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(
            loading ? View.VISIBLE : View.GONE
        );
        action.setEnabled(!loading);
        resend.setEnabled(!loading);
    }

    private void sendCode() {
        String entered =
            emailField.getText().toString()
                .trim().toLowerCase();

        if (stage == 0) email = entered;

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email).matches()) {
            emailField.setError("Enter a valid email");
            return;
        }

        setLoading(true);
        status.setText("Sending code...");

        executor.execute(() -> {
            SupabaseOtpAuth.Result result =
                SupabaseOtpAuth.sendCode(email);

            handler.post(() -> {
                setLoading(false);

                if (result.success) {
                    Intent home = new Intent(
                        NativeOtpActivity.this,
                        NativeHomeActivity.class
                    );
                    home.putExtra("access_token", accessToken);
                    home.putExtra("email", email);
                    startActivity(home);
                    finish();

                } else {
                    status.setText(result.message);
                }
            });
        });
    }

    private void verifyCode() {
        String code =
            codeField.getText().toString().trim();

        if (!code.matches("\\d{6}")) {
            codeField.setError(
                "Enter the six-digit code"
            );
            return;
        }

        setLoading(true);
        status.setText("Verifying code...");

        executor.execute(() -> {
            SupabaseOtpAuth.Result result =
                SupabaseOtpAuth.verifyCode(email, code);

            handler.post(() -> {
                setLoading(false);

                if (result.success &&
                    result.accessToken != null &&
                    !result.accessToken.isEmpty()) {

                    accessToken = result.accessToken;
                    showStage(2);
                    status.setText("Email verified.");

                } else if (result.success) {
                    status.setText(
                        "No login session was returned. " +
                        "Please try again."
                    );
                } else {
                    status.setText(result.message);
                }
            });
        });
    }

    private void savePassword() {
        String password =
            passwordField.getText().toString();

        if (password.length() < 6) {
            passwordField.setError(
                "Use at least six characters"
            );
            return;
        }

        setLoading(true);
        status.setText("Saving password...");

        executor.execute(() -> {
            SupabaseOtpAuth.Result result =
                SupabaseOtpAuth.setPassword(
                    accessToken, password
                );

            handler.post(() -> {
                setLoading(false);

                if (result.success) {
                    status.setText(
                        "Registration complete. " +
                        "You can now sign in."
                    );
                    action.setText("Back to login");
                    action.setOnClickListener(
                        v -> finish()
                    );
                    resend.setVisibility(View.GONE);

                } else {
                    status.setText(result.message);
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
