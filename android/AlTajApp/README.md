# AL-TAJ NET Android wrapper

This Android shell packages the complete AL-TAJ.NET web directory from
`extracted/altaj-source/AL-TAJ.NET` as app assets and opens the MikroTik
hotspot login endpoint through a WebView.

## Important behavior
- The app attempts to discover the active network's IPv4 default gateway and opens `http://GATEWAY/login`.
- If gateway discovery is unavailable, it displays the bundled `index.html` as a local preview. A local preview cannot authenticate to RouterOS.
- A manual gateway/login URL can be entered from the top-right menu.
- The original HTML, CSS, JavaScript, images, fonts, and RouterOS templates are packaged without editing them.
- The app does not contain router credentials or MikroTik API access.

## Build
Run GitHub Actions workflow **Build AL-TAJ Android APK** on branch
`feature/altaj-android-app`. The debug APK is uploaded as an Actions artifact.

## Validation boundary
A successful APK build proves packaging only. Login, speed selection, saved cards,
update toggles, status, logout, and Android captive-portal behavior still require
testing on the actual RouterOS hotspot and supported Android phones.

## AL-YAHYAWI portal compatibility marker

The bundled AL-TAJ.NET page now declares:

- `al-yahyawi-portal = AL-YAHYAWI`
- `al-yahyawi-protocol = 1`

Every visual variant that should be recognized by the AL-YAHYAWI app must carry these same two meta tags in the HTML `<head>`. Variants may change colors, logos, advertising images, ad dimensions, and layout, but must preserve the existing login/session JavaScript behavior and RouterOS request parameters.

The marker is a compatibility identifier, not a cryptographic proof of ownership. App-side enforcement must check the marker before displaying or interacting with a portal. Do not claim that other pages are blocked until that app-side check is implemented and tested.
