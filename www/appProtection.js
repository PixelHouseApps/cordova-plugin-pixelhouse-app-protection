'use strict';
var exec = require('cordova/exec');
function call(action, success, error) {
    exec(success, error, 'PixelHouseAppProtection', action, []);
}
exports.getPluginId = function (success, error) { call('getPluginId', success, error); };
exports.getApiVersion = function (success, error) { call('getApiVersion', success, error); };
exports.getPackageName = function (success, error) { call('getPackageName', success, error); };
exports.getSigningFingerprints = function (success, error) {
    call('getSigningFingerprints', success, error);
};
exports.checkApp = function (expectedPackage, allowedFingerprints, success, error) {
    exec(success, error, 'PixelHouseAppProtection', 'checkApp', [expectedPackage, allowedFingerprints]);
};
