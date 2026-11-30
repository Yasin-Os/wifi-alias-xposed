package com.yasin.wifialias;

import android.util.Log;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * WiFi Fake Name — LSPosed module.
 * Shows fake names (emoji allowed) instead of real SSIDs in the
 * Settings Wi-Fi list. DISPLAY ONLY: the real SSID is never changed,
 * so connecting still works exactly as before.
 *
 * v1.1: HiOS (TECNO) obfuscates its Wi-Fi classes, and its Settings
 * APK has no WifiEntry/AccessPoint at all — so v1.0's getTitle hooks
 * were silent no-ops. v1.1 also hooks TextView.setText in the
 * Settings process and swaps any exact SSID text for its alias at
 * the display layer. The getTitle hooks are kept for ROMs that do
 * have those classes.
 *
 * Mapping comes from built-in defaults below, overridden/extended by
 * a config file at /data/local/tmp/wifi-alias.txt (UTF-8, one per line):
 *   hazi=Free 🆓
 *   Shoag=Free WiFi 📶
 * Lines starting with # are comments. Edit the file from Termux:
 *   su -c 'echo "hazi=Free 🆓" > /data/local/tmp/wifi-alias.txt'
 * The module re-reads the file whenever it changes.
 */
public class Hook implements IXposedHookLoadPackage {

    private static final String TAG = "WiFiFakeName";
    private static final String CONFIG = "/data/local/tmp/wifi-alias.txt";

    // Default fake names. Edit the config file to change/add any of them.
    private static final String[][] DEFAULTS = {
            {"hazi", "Free 🆓"},
            {"Shoag", "Free WiFi 📶"},
            {"TP-Link_F76C_5G", "Free 5G 🚀"},
            {"Mahbub", "Free Net 🌐"},
            {"amoin", "Free ✨"},
            {"Ferdus Hasan 3G", "Free 3G 📡"},
            {"Farjana", "Free WiFi 💫"},
    };

    private static Map<String, String> map = null;
    private static long mapMtime = 0;

    private static synchronized Map<String, String> getMap() {
        File f = new File(CONFIG);
        long m = f.exists() ? f.lastModified() : 0;
        if (map != null && m == mapMtime) return map;
        Map<String, String> fresh = new HashMap<>();
        for (String[] d : DEFAULTS) fresh.put(d[0], d[1]);
        try {
            BufferedReader br = new BufferedReader(
                    new InputStreamReader(new FileInputStream(f), "UTF-8"));
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                int eq = line.indexOf('=');
                if (eq > 0) {
                    fresh.put(line.substring(0, eq).trim(),
                            line.substring(eq + 1).trim());
                }
            }
            br.close();
        } catch (Exception e) {
            // No config file yet — defaults only.
        }
        map = fresh;
        mapMtime = m;
        return fresh;
    }

    private static String alias(String title) {
        if (title == null) return null;
        String a = getMap().get(title);
        return a != null ? a : title;
    }

    private void hookTitle(ClassLoader cl, String className) {
        try {
            Class<?> c = XposedHelpers.findClass(className, cl);
            XposedHelpers.findAndHookMethod(c, "getTitle", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Object r = param.getResult();
                        if (r instanceof String) {
                            param.setResult(alias((String) r));
                        }
                    } catch (Throwable t) {
                        Log.w(TAG, "alias failed", t);
                    }
                }
            });
            Log.i(TAG, "hooked " + className + ".getTitle");
        } catch (Throwable t) {
            Log.i(TAG, "no hook for " + className + ": " + t.getMessage());
        }
    }

    // Display-layer hook: whatever sets the visible text of a TextView
    // in Settings, swap an exact SSID for its fake name. Only the
    // shown text changes; nothing underneath is touched.
    private void hookTextView(ClassLoader cl) {
        try {
            Class<?> tv = XposedHelpers.findClass("android.widget.TextView", cl);
            XposedHelpers.findAndHookMethod(tv, "setText",
                    CharSequence.class, TextView.BufferType.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            try {
                                Object o = param.args[0];
                                if (o == null) return;
                                String a = getMap().get(o.toString());
                                if (a != null) param.args[0] = a;
                            } catch (Throwable t) {
                                Log.w(TAG, "textview alias failed", t);
                            }
                        }
                    });
            Log.i(TAG, "hooked TextView.setText");
        } catch (Throwable t) {
            Log.i(TAG, "no TextView hook: " + t.getMessage());
        }
    }

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!"com.android.settings".equals(lpparam.packageName)) return;
        hookTitle(lpparam.classLoader, "com.android.settingslib.wifi.WifiEntry");
        hookTitle(lpparam.classLoader, "com.android.settingslib.wifi.AccessPoint");
        hookTextView(lpparam.classLoader);
    }
}
