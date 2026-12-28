import 'package:flutter/services.dart';

abstract final class TrackOlapLocation {
  static const _channel = MethodChannel('com.trackolap/location');

  static Future<String> _call(String name, [int? code]) async {
    final result = await _channel.invokeMethod<String>(name, code);
    if (result == null) throw StateError('Missing result for $name');
    return result;
  }

  static Future<String> mode() => _call('mode');
  static Future<String> status() => _call('status');
  static Future<String> requestPermissions() => _call('requestPermissions');
  static Future<String> recoveryStatus() => _call('recoveryStatus');
  static Future<String> batteryStatus() => _call('batteryStatus');
  static Future<String> backgroundRestrictionStatus() => _call('backgroundRestrictionStatus');
  static Future<String> showBatteryGuidance() => _call('showBatteryGuidance');
  static Future<String> init() => _call('init');
  static Future<String> startTracking() => _call('startTracking');
  static Future<String> endTracking() => _call('endTracking');
  static Future<String> punchState() => _call('punchState');
  static Future<String> sendAlert(int code) => _call('sendAlert', code);
  @Deprecated('Use init()')
  static Future<String> start() => _call('start');
  static Future<String> refresh() => _call('refresh');
  static Future<String> logout() => _call('logout');
  static Future<String> simulatePunch() => _call('simulatePunch');
}
