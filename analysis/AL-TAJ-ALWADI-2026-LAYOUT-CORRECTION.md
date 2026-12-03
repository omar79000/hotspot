# AL-TAJ.NET — Alwadi 2026 control placement correction

## What changed
- Added `css/alwadi2026-layout.css` and linked it after the existing theme styles.
- Repositioned the existing previous-card selector (`#se`) and speed selector (`#speed`) into one two-column row above the username/card input, matching the Alwadi 2026 control order.
- Kept the existing update checkbox and its explanatory text below the card field.
- Kept the existing login button and all existing application sections.

## Compatibility boundary
This is a CSS layout change. It does not replace or edit the form's existing JavaScript, RouterOS placeholders, input names, IDs, speed option values, data attributes, or event handlers. The existing selectors `#se`, `#speed`, `#chupdate`, `username-field`, `password-field`, and `parent-id="status"` remain in the markup.

The GitHub Actions package workflow compares the original runtime files against the extracted original archive before rebuilding the deployable ZIP:
- `js/main.min.js`
- `js/init.min.js`
- `js/domainGuard.js`
- `js/speedGate.js`
- `config/config.js`
- `login.html`, `alogin.html`, `logout.html`, `status.html`, `redirect.html`

## Test boundary
The runtime byte-comparison and ZIP integrity checks passed. They do not replace a live MikroTik hotspot test. Confirm saved-card selection, speed selection, update toggle, login, status, speed change, and logout on a test router before production deployment.
