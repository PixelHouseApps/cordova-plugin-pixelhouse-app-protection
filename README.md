# Pixel House App Protection

**Prototype 0.0.1 — experimental, not a production security solution.**

Android-only Cordova plugin for testing native integration with GDevelop. No additional permissions, SDKs or network calls at runtime. It reads the actual Android package name. It does not yet verify signatures or prevent cloning.

## Installation (manual fallback)

```sh
cordova plugin add https://github.com/PixelHouseApps/cordova-plugin-pixelhouse-app-protection.git
```

Automatic GDevelop cloud-build integration is not yet verified.

## API

Call after Cordova `deviceready`:

```js
var p = window.PixelHouseAppProtection;
if (p) {
  p.getPluginId(console.log, console.error); // PixelHouseAppProtection
  p.getApiVersion(console.log, console.error); // 1 (number)
  p.getPackageName(console.log, console.error); // installed package name
}
```

## Deutsch

Experimenteller Prototyp zum Test der nativen Android-Anbindung. Keine zusätzlichen Berechtigungen oder Netzwerkzugriffe zur Laufzeit. Noch kein Kopierschutz und keine Signaturprüfung. Die automatische Einbindung beim GDevelop-Cloud-Build muss getestet werden.

## License

MIT (proposed for this free plugin).
