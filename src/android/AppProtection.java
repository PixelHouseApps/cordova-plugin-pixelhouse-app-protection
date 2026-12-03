package com.pixelhouse.appprotection;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaPlugin;
import org.json.JSONArray;
import org.json.JSONObject;
import java.security.MessageDigest;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

public final class AppProtection extends CordovaPlugin {
    private static String normalize(String value) {
        String s = value.replace(":", "").replaceAll("\\s", "").toUpperCase(Locale.ROOT);
        if (!s.matches("[0-9A-F]{64}")) throw new IllegalArgumentException("Invalid SHA-256 fingerprint");
        return s;
    }

    @SuppressWarnings("deprecation")
    private static Set<String> fingerprints(Context context) throws Exception {
        PackageManager pm = context.getPackageManager();
        String name = context.getPackageName();
        Signature[] signatures;
        if (Build.VERSION.SDK_INT >= 28) {
            PackageInfo info = pm.getPackageInfo(name, PackageManager.GET_SIGNING_CERTIFICATES);
            if (info.signingInfo == null) throw new IllegalStateException("Signing information unavailable");
            signatures = info.signingInfo.getApkContentsSigners();
        } else {
            signatures = pm.getPackageInfo(name, PackageManager.GET_SIGNATURES).signatures;
        }
        if (signatures == null || signatures.length == 0) throw new IllegalStateException("No signing certificates");
        Set<String> result = new LinkedHashSet<>();
        for (Signature signature : signatures) {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(signature.toByteArray());
            StringBuilder hex = new StringBuilder(64);
            for (byte b : digest) hex.append(String.format(Locale.ROOT, "%02X", b & 255));
            result.add(hex.toString());
        }
        return result;
    }

    @Override
    public boolean execute(String action, JSONArray args, CallbackContext callback) {
        switch (action) {
            case "getPluginId": callback.success("PixelHouseAppProtection"); return true;
            case "getApiVersion": callback.success(1); return true;
            case "getPackageName":
            case "getSigningFingerprints":
            case "checkApp":
                cordova.getThreadPool().execute(() -> {
                    try {
                        Context context = cordova.getActivity();
                        if (context == null) throw new IllegalStateException("Android activity unavailable");
                        String actual = context.getPackageName();
                        if (action.equals("getPackageName")) { callback.success(actual); return; }
                        if (action.equals("getSigningFingerprints")) {
                            callback.success(new JSONArray(fingerprints(context))); return;
                        }
                        String expected = args.getString(0).trim();
                        if (expected.isEmpty()) throw new IllegalArgumentException("Expected package name is empty");
                        JSONArray input = args.getJSONArray(1);
                        Set<String> allowed = new LinkedHashSet<>();
                        for (int i = 0; i < input.length(); i++) allowed.add(normalize(input.getString(i)));
                        if (allowed.isEmpty()) throw new IllegalArgumentException("No allowed fingerprints configured");
                        Set<String> actualSigners = fingerprints(context);
                        boolean packageValid = expected.equals(actual);
                        boolean signatureValid = allowed.containsAll(actualSigners);
                        JSONObject result = new JSONObject();
                        result.put("packageName", actual);
                        result.put("fingerprints", new JSONArray(actualSigners));
                        result.put("packageValid", packageValid);
                        result.put("signatureValid", signatureValid);
                        result.put("valid", packageValid && signatureValid);
                        callback.success(result);
                    } catch (IllegalArgumentException e) {
                        callback.error("Invalid configuration: " + e.getMessage());
                    } catch (Exception e) {
                        callback.error("Native check failed: " + e.getClass().getSimpleName());
                    }
                });
                return true;
            default: return false;
        }
    }
}
