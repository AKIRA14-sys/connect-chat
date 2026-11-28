package app.xuppin.chat.nativeui;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Stage 4 – Improved native Android foundation screen for XUPPIN.
 * Pure Android Views only. No WebView. No HTML.
 * MainActivity (Capacitor) is still the launcher.
 */
public class NativeFoundationActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int bgColor = Color.parseColor("#0B1220");
        int cardColor = Color.parseColor("#111827");
        int cyan = Color.parseColor("#22D3EE");
        int softCyan = Color.parseColor("#67E8F9");
        int textPrimary = Color.parseColor("#F0F9FF");
        int textSecondary = Color.parseColor("#94A3B8");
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
        tagline.setText("Native Android Foundation");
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
        heading.setText("Stage 4 — Native UI Ready");
        heading.setTextColor(textPrimary);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        heading.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        card.addView(heading);

        TextView body = new TextView(this);
        body.setText(
                "This is a real native Android screen.\n\n" +
                "Built with pure Android Views only.\n" +
                "No website. No WebView. No HTML.\n\n" +
                "This is the foundation we will use for native login, chats, and more in the next stages."
        );
        body.setTextColor(textSecondary);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        body.setLineSpacing(dp(4), 1.2f);
        body.setPadding(0, dp(16), 0, 0);
        card.addView(body);

        // Button
        Button continueBtn = new Button(this);
        continueBtn.setText("Continue");
        continueBtn.setTextColor(Color.WHITE);
        continueBtn.setAllCaps(false);
        continueBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);

        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(buttonColor);
        btnBg.setCornerRadius(dp(14));
        continueBtn.setBackground(btnBg);

        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(52)
        );
        btnParams.topMargin = dp(28);
        continueBtn.setLayoutParams(btnParams);

        continueBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(NativeFoundationActivity.this,
                        "Native foundation is working", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        card.addView(continueBtn);
        root.addView(card);

        TextView footer = new TextView(this);
        footer.setText("XUPPIN · Stage 4 · Native UI Polish");
        footer.setTextColor(Color.parseColor("#64748B"));
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(40), 0, 0);
        root.addView(footer);

        scroll.addView(root);
        setContentView(scroll);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
