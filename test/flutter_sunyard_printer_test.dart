import 'package:flutter/services.dart';
import 'package:flutter_sunyard_printer/flutter_sunyard_printer.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  const channel = MethodChannel('flutter_sunyard_printer');
  final calls = <MethodCall>[];

  setUp(() {
    calls.clear();
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(channel, (call) async {
      calls.add(call);
      return null;
    });
  });

  test('text sends printText with the text', () async {
    await SunyardPrinter.text('hello');
    expect(calls.single.method, 'printText');
    expect(calls.single.arguments, {'text': 'hello'});
  });

  test('image sends printImage with base64', () async {
    await SunyardPrinter.image('abc=');
    expect(calls.single.method, 'printImage');
    expect(calls.single.arguments, {'base64': 'abc='});
  });
}
