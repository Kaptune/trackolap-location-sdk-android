import 'package:flutter/services.dart';

abstract final class TrackOlapLocation {
  static const _channel = MethodChannel('com.trackolap/location');

  static Future<String> _call(String name) async {
    final result = await _channel.invokeMethod<String>(name);
    if (result == null) throw StateError('Missing result for $name');
    return result;
  }

  static Future<String> mode() => _call('mode');
  static Future<String> status() => _call('status');
  static Future<String> requestPermissions() => _call('requestPermissions');
  static Future<String> start() => _call('start');
  static Future<String> refresh() => _call('refresh');
  static Future<String> logout() => _call('logout');
  static Future<String> simulatePunch() => _call('simulatePunch');
}
