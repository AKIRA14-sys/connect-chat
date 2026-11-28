package app.xuppin.chat.nativeui;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Stage 3 – first genuine native Android screen for XUPPIN.
 * Uses only framework Views (no WebView, no HTML, no Compose).
 * Does not replace the existing Capacitor MainActivity launcher.
 */
public class NativeFoundationActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Dark navy background matching XUPPIN identity
        int bgColor = Color.parseColor("#0B1220");
        int cardColor = Color.parseColor("#111827");
        int cyan = Color.parseColor("#22D3EE");
        int softCyan = Color.parseColor("#67E8F9");
        int textPrimary = Color.parseColor("#F0F9FF");
        int textSecondary = Color.parseColor("#94A3B8");

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(bgColor);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(24), dp(48), dp(24), dp(48));
        root.setBackgroundColor(bgColor);

        // Brand mark
        TextView brand = new TextView(this);
        brand.setText("XUPPIN");
        brand.setTextColor(cyan);
        brand.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
        brand.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        brand.setLetterSpacing(0.18f);
        brand.setGravity(Gravity.CENTER);
        root.addView(brand);

        TextView tagline = new TextView(this);
        tagline.setText("Native Android Foundation");
        tagline.setTextColor(softCyan);
        tagline.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tagline.setGravity(Gravity.CENTER);
        tagline.setPadding(0, dp(8), 0, dp(32));
        root.addView(tagline);

        // Card
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(24), dp(28), dp(24), dp(28));

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(cardColor);
        cardBg.setCornerRadius(dp(20));
        cardBg.setStroke(dp(1), Color.parseColor("#1E3A5F"));
        card.setBackground(cardBg);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        card.setLayoutParams(cardParams);

        TextView heading = new TextView(this);
        heading.setText("Stage 3 — Native Screen");
        heading.setTextColor(textPrimary);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        heading.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        card.addView(heading);

        TextView body = new TextView(this);
        body.setText(
                "This screen is built with pure Android Views " +
                "(LinearLayout, TextView, ScrollView).\n\n" +
                "It proves XUPPIN can display a real native Android interface " +
                "without HTML or a WebView.\n\n" +
                "This is only the first foundation step. " +
                "The app still launches through the existing Capacitor WebView. " +
                "Full native authentication and navigation will come in later stages."
        );
        body.setTextColor(textSecondary);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        body.setLineSpacing(dp(4), 1.15f);
        body.setPadding(0, dp(16), 0, 0);
        card.addView(body);

        TextView note = new TextView(this);
        note.setText("• No WebView\n• No HTML\n• Pure Android foundation");
        note.setTextColor(cyan);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        note.setPadding(0, dp(20), 0, 0);
        card.addView(note);

        root.addView(card);

        TextView footer = new TextView(this);
        footer.setText("XUPPIN · Incremental native migration");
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
