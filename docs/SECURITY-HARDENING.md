# Security hardening (custom branch)

This branch is a restrictive profile for the user's launcher, not a Linux sandbox or a VPN.

- New rootfs installations use HTTPS and require a detached OpenPGP signature from the exact published Arch Linux ARM primary signing key. Invalid/missing signatures stop installation before extraction. Offline imported archives can include the matching .sig; the public key is still fetched over HTTPS and pinned by fingerprint. Existing installations are not reinstalled or retroactively attested.
- Widget HTTP is limited to the exact weather routes and request shapes in WidgetPrivacy. No body/custom headers, no unlisted redirect. WebSockets, remote assets and embedded WebView networking are disabled. Direct widget shell sources and actions are limited to the known custom launcher helper commands. Other widget functions may no longer work.
- Location, calendar, call log, SMS, notifications, clipboard and shortcut listing are restricted in the widget service. Android permissions and deliberately granted Linux/PhoneBridge access are separate; revoke unneeded permissions in Android. Native agent launch, terminal sessions and separately installed Codex/Desktop Commander retain networking. Widgets are not isolated from a user-controlled or compromised Linux installation.
- Default weather uses only a manually entered city. Older restored widget files may retain their original labels; the runtime rejects IP-only and numeric coordinate requests to wttr.in and suppresses location sources.
- Automatic announcements and GitHub stars are disabled. dpaste upload is disabled; local QR/link sharing and downloads remain.
- The private rotating log records launcher HTTP attempts plus widget policy decisions, with only scheme/host/port, time and decision. Run `omalauncher network-log` after Linux provisioning; it does not record content, query strings, tokens or all Linux/Android network traffic. It is not a tamper-proof forensic log. Android VPN capture is needed for system-wide network verification.

Release APK updates still require the same signing certificate; do not uninstall a working installation without a verified external backup. Physical and fresh-install tests are required before use.
