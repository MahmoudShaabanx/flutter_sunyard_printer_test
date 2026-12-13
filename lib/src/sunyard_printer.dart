/*
 * flutter_sunyard_printer
 * Created by Mauro Es.
 *
 * Copyright (c) 2021. All rights reserved.
 * See LICENSE for distribution and usage details.
 */

import 'dart:async';

import 'package:flutter/services.dart';

class SunyardPrinter {
  static const String printTextMethod = 'printText';
  static const String printImageMethod = 'printImage';

  static const MethodChannel _channel =
      MethodChannel('flutter_sunyard_printer');

  /// Prints [text] on the built-in printer.
  ///
  /// Throws a [PlatformException] if the printer reports an error
  /// (for example out of paper).
  static Future<void> text(String text) async {
    await _channel.invokeMethod<void>(printTextMethod, {'text': text});
  }

  /// Prints a base64-encoded image on the built-in printer.
  ///
  /// Throws a [PlatformException] if the printer reports an error.
  static Future<void> image(String base64) async {
    await _channel.invokeMethod<void>(printImageMethod, {'base64': base64});
  }
}
