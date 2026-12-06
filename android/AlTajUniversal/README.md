# Hotspot Universal for Android

A separate generic Android WebView app for opening captive-portal pages on Wi-Fi networks. It does **not** require the AL-YAHYAWI marker or protocol metadata.

## Behavior
- Detects the active Wi-Fi IPv4 gateway.
- Tries common Android/Google/Microsoft captive-portal connectivity probes and follows HTTP(S) redirects to a login page.
- If no redirect is detected, it checks whether the gateway root serves HTML.
- Provides manual HTTP/HTTPS URL entry when a network does not expose its portal automatically.
- Allows portal navigation to other HTTP/HTTPS hosts because some providers use a separate authentication host.
- Does not contain MikroTik credentials, RouterOS API access, or a hard-coded login/speed protocol.

## Compatibility limits
This app displays the web page supplied by the network. It does not convert unrelated login systems into the AL-TAJ/MikroTik interface. Username/password fields, payment, speed selection, logout, and session behavior are controlled by each network's own page and server. A portal that requires a native app, a certificate-installed VPN, unsupported browser features, or a special Android captive-portal flow may not work inside this WebView.

Automatic detection cannot be guaranteed for every network. Some networks do not redirect standard connectivity checks; use **Open address** and enter the provider's portal URL or gateway address.

## Build
Run the **Build Hotspot Universal Android APK** workflow on branch
`feature/altaj-android-universal`. The debug APK is uploaded as an Actions artifact.

A successful CI build confirms APK compilation and packaging only. Real portal behavior still needs testing on different Wi-Fi networks and Android phones.
