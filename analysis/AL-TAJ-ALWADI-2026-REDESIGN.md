# AL-TAJ.NET — Alwadi 2026 visual redesign

## Result

A separate deployable package was created as `AL-TAJ.NET-Alwadi2026.zip`. The original `AL-TAJ.NET.rar.zip` remains untouched.

## Source extraction

- Alwadi 2026 source: `extracted/alwadi2026/alwadi2026/`
- Original AL-TAJ source: `extracted/altaj-source/AL-TAJ.NET/`

## Visual-only changes to AL-TAJ

1. Added `css/alwadi2026-theme.css`, adapting the Alwadi 2026 dark cosmic background, glass panels, gold accents, rounded controls, and mobile layout to AL-TAJ's existing class names.
2. Added `img/bg-space.jpg` from the Alwadi 2026 package.
3. Added one stylesheet link to `index.html`, after the existing `brand.css` link.

## Compatibility preservation

The GitHub Actions validation compared the extracted original AL-TAJ archive from `main` with the redesigned source. Every pre-existing file remained byte-identical except `index.html`; after removing the one added stylesheet-link line, `index.html` also matched byte-for-byte.

Therefore the following remain unchanged:
- `login.html`, `alogin.html`, `logout.html`, `status.html`, and `redirect.html`
- `config/config.js`
- All existing `js/*` files, including `main.min.js`, `init.min.js`, `domainGuard.js`, and `speedGate.js`
- Existing CSS, fonts, icons, and image assets

The CSS brace-balance check passed and the deployable ZIP was generated successfully.

## Package

- File: `AL-TAJ.NET-Alwadi2026.zip`
- SHA-256: recorded in `AL-TAJ.NET-Alwadi2026.zip.sha256`

## Test boundary

This verifies source preservation and package creation. It does **not** claim a live MikroTik/RouterOS login test or field test. Install the new ZIP on a test hotspot first; keep the original archive as rollback.
