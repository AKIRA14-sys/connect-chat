package app.xuppin.chat.nativeui;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class NativeHomeActivity extends Activity {

    private int dp(int value) {
        return Math.round(
            value * getResources().getDisplayMetrics().density
        );
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String email = getIntent().getStringExtra("email");
        String token = getIntent().getStringExtra("access_token");

        boolean validSession =
            token != null && !token.isEmpty();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(28), dp(32), dp(28), dp(32));
        root.setBackgroundColor(Color.rgb(11, 18, 32));

        TextView brand = new TextView(this);
        brand.setText("XUPPIN");
        brand.setTextColor(Color.rgb(34, 211, 238));
        brand.setTextSize(30);
        brand.setTypeface(null, Typeface.BOLD);
        brand.setGravity(Gravity.CENTER);
        root.addView(brand);

        TextView heading = new TextView(this);
        heading.setText(
            validSession ? "Welcome to XUPPIN" : "Session unavailable"
        );
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(24);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(0, dp(35), 0, dp(12));
        root.addView(heading);

        TextView account = new TextView(this);
        account.setText(
            validSession
                ? "Signed in as\n" + (email == null ? "" : email)
                : "Please return to the login screen and sign in again."
        );
        account.setTextColor(Color.LTGRAY);
        account.setTextSize(15);
        account.setGravity(Gravity.CENTER);
        root.addView(account);

        TextView information = new TextView(this);
        information.setText(
            "Your native account screen is connected. " +
            "Messaging and calls will be connected in later stages."
        );
        information.setTextColor(Color.rgb(148, 163, 184));
        information.setTextSize(14);
        information.setGravity(Gravity.CENTER);
        information.setPadding(0, dp(28), 0, dp(28));
        root.addView(information);

        Button back = new Button(this);
        back.setText("Return to sign in");
        back.setAllCaps(false);
        back.setOnClickListener(v -> finish());

        root.addView(back, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(52)
        ));

        setContentView(root);
    }
}
