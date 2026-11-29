package app.xuppin.chat.nativeui;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Stage 6 – Native Login screen connected to real Supabase Auth.
 * Pure Android Views + pure Java HTTP call. No WebView.
 */
public class NativeLoginActivity extends Activity {

    private EditText emailInput;
    private EditText passwordInput;
    private Button loginBtn;
    private ProgressBar progressBar;
    private TextView statusText;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int bgColor = Color.parseColor("#0B1220");
        int cardColor = Color.parseColor("#111827");
        int cyan = Color.parseColor("#22D3EE");
        int softCyan = Color.parseColor("#67E8F9");
        int textPrimary = Color.parseColor("#F0F9FF");
        int textSecondary = Color.parseColor("#94A3B8");
        int inputBg = Color.parseColor("#0F172A");
        int buttonColor = Color.parseColor("#0EA5E9");

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(bgColor);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(24), dp(48), dp(24), dp(48));
        root.setBackgroundColor(bgColor);

        // Brand
        TextView brand = new TextView(this);
        brand.setText("XUPPIN");
        brand.setTextColor(cyan);
        brand.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);
        brand.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        brand.setLetterSpacing(0.18f);
        brand.setGravity(Gravity.CENTER);
        root.addView(brand);

        TextView tagline = new TextView(this);
        tagline.setText("Sign in to continue");
        tagline.setTextColor(softCyan);
        tagline.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tagline.setGravity(Gravity.CENTER);
        tagline.setPadding(0, dp(8), 0, dp(36));
        root.addView(tagline);

        // Card
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(24), dp(28), dp(24), dp(28));

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(cardColor);
        cardBg.setCornerRadius(dp(22));
        cardBg.setStroke(dp(1), Color.parseColor("#1E3A5F"));
        card.setBackground(cardBg);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        card.setLayoutParams(cardParams);

        TextView heading = new TextView(this);
        heading.setText("Welcome back");
        heading.setTextColor(textPrimary);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        heading.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        card.addView(heading);

        TextView subtitle = new TextView(this);
        subtitle.setText("Native login connected to Supabase");
        subtitle.setTextColor(textSecondary);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        subtitle.setPadding(0, dp(8), 0, dp(24));
        card.addView(subtitle);

        // Email
        TextView emailLabel = new TextView(this);
        emailLabel.setText("Email");
        emailLabel.setTextColor(textSecondary);
        emailLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        card.addView(emailLabel);

        emailInput = new EditText(this);
        emailInput.setHint("you@example.com");
        emailInput.setHintTextColor(Color.parseColor("#64748B"));
        emailInput.setTextColor(textPrimary);
        emailInput.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        emailInput.setPadding(dp(16), dp(14), dp(16), dp(14));
        emailInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);

        GradientDrawable inputBgDrawable = new GradientDrawable();
        inputBgDrawable.setColor(inputBg);
        inputBgDrawable.setCornerRadius(dp(12));
        inputBgDrawable.setStroke(dp(1), Color.parseColor("#1E3A5F"));
        emailInput.setBackground(inputBgDrawable);

        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        inputParams.topMargin = dp(6);
        inputParams.bottomMargin = dp(16);
        emailInput.setLayoutParams(inputParams);
        card.addView(emailInput);

        // Password
        TextView passwordLabel = new TextView(this);
        passwordLabel.setText("Password");
        passwordLabel.setTextColor(textSecondary);
        passwordLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        card.addView(passwordLabel);

        passwordInput = new EditText(this);
        passwordInput.setHint("••••••••");
        passwordInput.setHintTextColor(Color.parseColor("#64748B"));
        passwordInput.setTextColor(textPrimary);
        passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        passwordInput.setPadding(dp(16), dp(14), dp(16), dp(14));
        passwordInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        passwordInput.setBackground(inputBgDrawable.getConstantState().newDrawable());

        LinearLayout.LayoutParams passParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        passParams.topMargin = dp(6);
        passParams.bottomMargin = dp(20);
        passwordInput.setLayoutParams(passParams);
        card.addView(passwordInput);

        // Progress
        progressBar = new ProgressBar(this);
        progressBar.setVisibility(View.GONE);
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(
                dp(36), dp(36)
        );
        progressParams.gravity = Gravity.CENTER_HORIZONTAL;
        progressParams.bottomMargin = dp(12);
        progressBar.setLayoutParams(progressParams);
        card.addView(progressBar);

        // Status text
        statusText = new TextView(this);
        statusText.setTextColor(softCyan);
        statusText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 0, 0, dp(12));
        card.addView(statusText);

        // Login button
        loginBtn = new Button(this);
        loginBtn.setText("Sign in");
        loginBtn.setTextColor(Color.WHITE);
        loginBtn.setAllCaps(false);
        loginBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);

        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(buttonColor);
        btnBg.setCornerRadius(dp(14));
        loginBtn.setBackground(btnBg);

        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(52)
        );
        loginBtn.setLayoutParams(btnParams);

        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });


        card.addView(loginBtn);

        Button createAccountBtn = new Button(this);
        createAccountBtn.setText("Create account with email code");
        createAccountBtn.setAllCaps(false);
        createAccountBtn.setOnClickListener(v ->
            startActivity(new Intent(
                NativeLoginActivity.this,
                NativeOtpActivity.class
            ))
        );

        LinearLayout.LayoutParams createParams =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(50)
            );

        createParams.topMargin = dp(10);
        card.addView(createAccountBtn, createParams);
    
        root.addView(card);

        TextView footer = new TextView(this);
        footer.setText("XUPPIN · Stage 6 · Native Supabase Login");
        footer.setTextColor(Color.parseColor("#64748B"));
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(40), 0, 0);
        root.addView(footer);

        scroll.addView(root);
        setContentView(scroll);
    }

    private void attemptLogin() {
        final String email = emailInput.getText().toString().trim();
        final String password = passwordInput.getText().toString();

        if (email.isEmpty() || !email.contains("@")) {
            Toast.makeText(this, "Enter a valid email", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);
        statusText.setText("Signing in...");

        executor.execute(new Runnable() {
            @Override
            public void run() {
                final SupabaseAuth.AuthResult result = SupabaseAuth.signInWithPassword(email, password);

                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        setLoading(false);
                        if (result.success &&
                        result.accessToken != null &&
                        !result.accessToken.isEmpty()) {

                    Intent home = new Intent(
                        NativeLoginActivity.this,
                        NativeHomeActivity.class
                    );
                    home.putExtra("access_token", result.accessToken);
                    home.putExtra("email", result.email);
                    startActivity(home);
                    finish();

                } else if (result.success) {
                    statusText.setText(
                        "Login succeeded, but no session token was returned."
                    );
                } else {
                            statusText.setText(result.message);
                            Toast.makeText(NativeLoginActivity.this,
                                    result.message, Toast.LENGTH_LONG).show();
                        }
                    }
                });
            }
        });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        loginBtn.setEnabled(!loading);
        emailInput.setEnabled(!loading);
        passwordInput.setEnabled(!loading);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
