# WiFi Fake Name — LSPosed module (v1.1)

Settings-er Wi-Fi list-e ashol SSID-er bodle fake nam dekhay
(emoji-o cholbe). **Shudhu dekhano** — ashol SSID bodlay na,
tai connection-e kichu hoy na.

**v1.1:** HiOS (TECNO)-er Settings APK-e `WifiEntry`/`AccessPoint`
class nei (obfuscated) — tai v1.0 kaj koreni. v1.1-e display layer-e
`TextView.setText` hook jog kora hoyeche, tai HiOS-eo kaj kore.

**v1.2:** notun sundor UI — dark clean design, fake-nam card list,
setup steps, config help. App-e ekhon config file theke ashol
mapping-o dekhay.

## Default fake nam

| Ashol SSID | Dekhabe |
|---|---|
| hazi | Free 🆓 |
| Shoag | Free WiFi 📶 |
| TP-Link_F76C_5G | Free 5G 🚀 |
| Mahbub | Free Net 🌐 |
| amoin | Free ✨ |
| Ferdus Hasan 3G | Free 3G 📡 |
| Farjana | Free WiFi 💫 |

## Nijer nam

Termux-e (root):

```
su -c 'echo "hazi=Free 🆓" > /data/local/tmp/wifi-alias.txt'
```

Format: `SSID=Fake Nam` — ek line-e ekta, `#` diye comment.
File bodlale module nijei abar pore nebe, restart lage na.

## Chalu korte

1. APK install koro
2. LSPosed Manager-e module-ta ON koro
3. Scope-e **Settings** (`com.android.settings`) tick dao
4. Soft restart dao

## Build

GitHub Actions-e auto build hoy — `Build APK` workflow-er artifact
(`wifi-fake-name-apk`) theke APK download koro.
