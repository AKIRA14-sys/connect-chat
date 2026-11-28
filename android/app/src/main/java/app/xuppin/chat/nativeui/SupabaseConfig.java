package app.xuppin.chat.nativeui;

/**
 * Stage 6 – Supabase configuration for native Android.
 *
 * These values match the ones already used by the XUPPIN website.
 * Later we can move them to a safer place (BuildConfig / local.properties).
 */
public final class SupabaseConfig {

    // Same project used by the web app
    public static final String SUPABASE_URL = "https://hqodsfliamkuzetqmwbl.supabase.co";
    public static final String SUPABASE_ANON_KEY = "sb_publishable_cyTPqk_BYTE1hZK9Reagkw_l2s7WMgg";

    private SupabaseConfig() {
        // no instances
    }
}
