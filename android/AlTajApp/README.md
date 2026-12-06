# AL-YAHYAWI Android hotspot portal

This Android app packages the approved AL-TAJ.NET web directory from
`extracted/altaj-source/AL-TAJ.NET` as app assets and opens the MikroTik
hotspot login endpoint through a WebView.

## Important behavior
- The app detects the active Wi-Fi gateway and checks the served `index.html` (or gateway root) before showing it.
- It opens a portal only when both AL-YAHYAWI metadata values match; otherwise it shows a rejection message and leaves the WebView blank.
- Manual gateway entry is available for troubleshooting but never bypasses the metadata check.
- The approved hotspot HTML, CSS, JavaScript, images, and fonts are packaged as local assets; the live page is still served by the connected MikroTik.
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

## Runtime portal allow-check

Before rendering a portal, the app probes the connected Wi-Fi gateway for an HTML page containing both exact metadata values:

- `name="al-yahyawi-portal" content="AL-YAHYAWI"`
- `name="al-yahyawi-protocol" content="1"`

The app only opens the page after both values are found, and restricts top-level WebView navigation to the approved gateway host. Manual gateway entry does not bypass the check. Pages with different themes, images, ad placements, or ad dimensions can all be accepted by carrying the same metadata and retaining the existing compatible hotspot behavior.

This marker is a compatibility identifier, not cryptographic authentication: another administrator could copy the same metadata. The check prevents accidental opening of unrelated hotspot pages, but must not be described as proof of trusted ownership.
