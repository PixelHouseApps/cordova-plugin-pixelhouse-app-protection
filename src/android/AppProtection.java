package com.pixelhouse.appprotection;

import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaPlugin;
import org.json.JSONArray;

public final class AppProtection extends CordovaPlugin {
    @Override
    public boolean execute(String action, JSONArray args, CallbackContext callback) {
        switch (action) {
            case "getPluginId":
                callback.success("PixelHouseAppProtection");
                return true;
            case "getApiVersion":
                callback.success(1);
                return true;
            case "getPackageName":
                try {
                    if (cordova.getActivity() == null) {
                        callback.error("Android activity unavailable");
                    } else {
                        callback.success(cordova.getActivity().getPackageName());
                    }
                } catch (RuntimeException e) {
                    callback.error("Unable to read Android package name");
                }
                return true;
            default:
                return false;
        }
    }
}
