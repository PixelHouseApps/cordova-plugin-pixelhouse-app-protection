# Pixel House App Protection

**Prototype 0.0.2 — experimental, not production-ready.**

Android-only Cordova plugin for GDevelop. No additional permissions, SDKs or network calls at runtime. Version 0.0.1 was successfully tested with GDevelop Cloud Build using a GitHub dependency. Version 0.0.2 adds native package and signing certificate checks; Android testing is pending.

## Installation (manual fallback)

```sh
cordova plugin add https://github.com/PixelHouseApps/cordova-plugin-pixelhouse-app-protection.git#v0.0.2
```

## API

Call after Cordova `deviceready`:

```js
var p = window.PixelHouseAppProtection;
p.getPluginId(console.log, console.error);
p.getApiVersion(console.log, console.error); // 1
p.getPackageName(console.log, console.error);
p.getSigningFingerprints(console.log, console.error); // array of SHA-256 hex strings
// Replace the placeholder with independently trusted certificate fingerprints.
p.checkApp('com.pixelhouse.protectiontest', ['YOUR_64_HEX_SHA256'], console.log, console.error);
```

`checkApp` returns `{packageName, fingerprints, packageValid, signatureValid, valid}`. Fingerprints are case-insensitive; colons and whitespace are accepted. Every current APK signer must be in the allowlist. Past signing certificates are not automatically trusted. Empty or malformed configuration and native errors use the error callback, not a mismatch result. Use the actual app signing certificate, not necessarily the upload certificate. Never automatically trust the fingerprint read from the app being checked in production.

Android API 28+ uses current APK signers; older versions use the legacy signature API. No automatic app blocking or advertising control. Local checks can be bypassed and cannot detect unchanged redistributed APKs.

## Deutsch

Experimenteller Prototyp mit nativer Paketnamen- und SHA-256-Zertifikatsprüfung. Mehrere zulässige Zertifikate möglich; alle aktuellen Signaturen müssen zugelassen sein. Technische Fehler werden getrennt von Abweichungen gemeldet. Keine zusätzlichen Berechtigungen oder Netzwerkzugriffe. Kein vollständiger Kopierschutz. Android-Test für 0.0.2 steht noch aus.

## License

MIT.
