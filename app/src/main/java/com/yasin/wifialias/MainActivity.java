package com.yasin.wifialias;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * WiFi Fake Name — v1.2: clean dark UI.
 * Header + status pill, fake-name cards, setup steps, config help.
 * The mapping list reads /data/local/tmp/wifi-alias.txt when it can,
 * so it shows the names actually in use; otherwise the defaults.
 */
public class MainActivity extends Activity {

    // Clean dark palette — one accent, no clutter.
    private static final int BG = 0xFF0E1218;
    private static final int CARD = 0xFF171D26;
    private static final int CARD_STROKE = 0xFF232B36;
    private static final int CODE_BG = 0xFF0A0E13;
    private static final int ICON_BG = 0xFF12283A;
    private static final int ICON_STROKE = 0xFF1E3A52;
    private static final int TEXT = 0xFFF2F5F7;
    private static final int MUTED = 0xFF8A94A3;
    private static final int CODE_TEXT = 0xFFC9D1D9;
    private static final int ACCENT = 0xFF38BDF8;
    private static final int GREEN = 0xFF34D399;
    private static final int GREEN_BG = 0xFF123B2E;

    private static final String CONFIG = "/data/local/tmp/wifi-alias.txt";

    private static final String[][] DEFAULTS = {
            {"hazi", "Free 🆓"},
            {"Shoag", "Free WiFi 📶"},
            {"TP-Link_F76C_5G", "Free 5G 🚀"},
            {"Mahbub", "Free Net 🌐"},
            {"amoin", "Free ✨"},
            {"Ferdus Hasan 3G", "Free 3G 📡"},
            {"Farjana", "Free WiFi 💫"},
    };

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                getResources().getDisplayMetrics());
    }

    private GradientDrawable rounded(int color, int radiusDp, int strokeColor, int strokeDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) d.setStroke(dp(strokeDp), strokeColor);
        return d;
    }

    private TextView tv(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private TextView section(String s) {
        TextView t = tv(s, 16, TEXT, true);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(24);
        p.bottomMargin = dp(10);
        t.setLayoutParams(p);
        return t;
    }

    private LinearLayout mappingRow(String ssid, String fake) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(rounded(CARD, 16, CARD_STROKE, 1));
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        cp.bottomMargin = dp(10);
        card.setLayoutParams(cp);

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        left.addView(tv(ssid, 15, TEXT, true));
        TextView sub = tv("আসল নাম", 11, MUTED, false);
        sub.setPadding(0, dp(2), 0, 0);
        left.addView(sub);
        card.addView(left);

        TextView arrow = tv("→", 18, ACCENT, true);
        arrow.setPadding(dp(8), 0, dp(8), 0);
        card.addView(arrow);

        TextView right = tv(fake, 15, ACCENT, true);
        right.setGravity(Gravity.END);
        right.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(right);
        return card;
    }

    private LinearLayout stepRow(int n, String s) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p.bottomMargin = dp(12);
        row.setLayoutParams(p);

        TextView num = tv(String.valueOf(n), 14, 0xFFFFFFFF, true);
        num.setGravity(Gravity.CENTER);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(ACCENT);
        num.setBackground(circle);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(dp(28), dp(28));
        np.rightMargin = dp(12);
        num.setLayoutParams(np);
        row.addView(num);

        TextView t = tv(s, 14, TEXT, false);
        t.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(t);
        return row;
    }

    private List<String[]> loadMappings() {
        Map<String, String> m = new LinkedHashMap<>();
        for (String[] d : DEFAULTS) m.put(d[0], d[1]);
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(
                    new FileInputStream(new File(CONFIG)), "UTF-8"));
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                int eq = line.indexOf('=');
                if (eq > 0) {
                    m.put(line.substring(0, eq).trim(),
                            line.substring(eq + 1).trim());
                }
            }
            br.close();
        } catch (Exception e) {
            // No config file readable — defaults only.
        }
        List<String[]> list = new ArrayList<>();
        for (Map.Entry<String, String> e : m.entrySet()) {
            list.add(new String[]{e.getKey(), e.getValue()});
        }
        return list;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(20));
        sv.addView(root);

        // Header: icon + title.
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView icon = tv("📶", 28, TEXT, false);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(rounded(ICON_BG, 16, ICON_STROKE, 1));
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(56), dp(56));
        ip.rightMargin = dp(14);
        icon.setLayoutParams(ip);
        header.addView(icon);
        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.addView(tv("WiFi Fake Name", 24, TEXT, true));
        TextView sub = tv("Wi-Fi-র আসল নামের বদলে ফেক নাম দেখাও", 13, MUTED, false);
        sub.setPadding(0, dp(4), 0, 0);
        titleCol.addView(sub);
        header.addView(titleCol);
        root.addView(header);

        // Status pill.
        TextView pill = tv("v1.2  •  HiOS-এ কাজ করে", 12, GREEN, true);
        pill.setBackground(rounded(GREEN_BG, 20, 0, 0));
        pill.setPadding(dp(14), dp(7), dp(14), dp(7));
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        pp.topMargin = dp(16);
        pill.setLayoutParams(pp);
        root.addView(pill);

        // Fake-name cards (from config when readable).
        root.addView(section("তোমার ফেক নাম"));
        for (String[] m : loadMappings()) {
            root.addView(mappingRow(m[0], m[1]));
        }

        // Setup steps.
        root.addView(section("চালু করতে"));
        root.addView(stepRow(1, "LSPosed Manager-এ মডিউলটা ON করো"));
        root.addView(stepRow(2, "Scope-এ Settings (com.android.settings) টিক দাও"));
        root.addView(stepRow(3, "Soft restart দাও — তারপর Wi-Fi খুলে দেখো"));

        // Change names.
        root.addView(section("নিজের নাম বদলাতে"));
        LinearLayout code = new LinearLayout(this);
        code.setOrientation(LinearLayout.VERTICAL);
        code.setBackground(rounded(CODE_BG, 14, CARD_STROKE, 1));
        code.setPadding(dp(14), dp(12), dp(14), dp(12));
        TextView cmd = tv("su -c 'echo \"hazi=Free 🆓\" > /data/local/tmp/wifi-alias.txt'",
                12, CODE_TEXT, false);
        cmd.setTypeface(Typeface.MONOSPACE);
        cmd.setTextIsSelectable(true);
        code.addView(cmd);
        root.addView(code);
        TextView note = tv("ফাইল বদলালে নিজে থেকেই নতুন নাম ধরবে — restart লাগে না।",
                12, MUTED, false);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        np.topMargin = dp(10);
        note.setLayoutParams(np);
        root.addView(note);

        // Footer.
        TextView foot = tv("শুধু দেখানো — আসল SSID বদলায় না, কানেকশনে কিছু হয় না।",
                12, MUTED, false);
        foot.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        fp.topMargin = dp(24);
        foot.setLayoutParams(fp);
        root.addView(foot);

        setContentView(sv);
    }
}
