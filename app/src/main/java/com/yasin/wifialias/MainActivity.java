package com.yasin.wifialias;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ScrollView sv = new ScrollView(this);
        TextView tv = new TextView(this);
        tv.setTextSize(16);
        tv.setPadding(32, 32, 32, 32);
        tv.setText(
                "WiFi Fake Name v1.1\n\n"
                + "Settings-er Wi-Fi list-e ashol SSID-er bodle fake nam dekhay.\n"
                + "Shudhu dekhano — ashol nam bodlay na, connection-e kichu hoy na.\n"
                + "v1.1: HiOS-eo kaj kore (display hook).\n\n"
                + "Chalu korte:\n"
                + "1. LSPosed Manager-e module-ta ON koro\n"
                + "2. Scope-e Settings (com.android.settings) tick dao\n"
                + "3. Phone soft restart dao (LSPosed theke)\n\n"
                + "Default fake nam:\n"
                + "hazi = Free 🆓\n"
                + "Shoag = Free WiFi 📶\n"
                + "TP-Link_F76C_5G = Free 5G 🚀\n"
                + "Mahbub = Free Net 🌐\n"
                + "amoin = Free ✨\n"
                + "Ferdus Hasan 3G = Free 3G 📡\n"
                + "Farjana = Free WiFi 💫\n\n"
                + "Nijer nam bodlate / notun SSID jukto korte, Termux-e:\n"
                + "su -c 'echo \"hazi=Free 🆓\" > /data/local/tmp/wifi-alias.txt'\n\n"
                + "Format: SSID=Fake Nam (ek line-e ekta, # diye comment).\n"
                + "File bodlale module nijei abar pore nebe — restart lage na.\n"
        );
        sv.addView(tv);
        setContentView(sv);
    }
}
