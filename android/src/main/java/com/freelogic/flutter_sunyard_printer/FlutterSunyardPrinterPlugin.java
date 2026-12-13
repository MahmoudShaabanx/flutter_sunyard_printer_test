package com.freelogic.flutter_sunyard_printer;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;

import io.flutter.embedding.engine.plugins.FlutterPlugin;
import io.flutter.plugin.common.MethodCall;
import io.flutter.plugin.common.MethodChannel;
import io.flutter.plugin.common.MethodChannel.MethodCallHandler;
import io.flutter.plugin.common.MethodChannel.Result;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FlutterSunyardPrinterPlugin implements FlutterPlugin, MethodCallHandler {
  private static final String TAG = "SunyardPrinter";
  private static final String PRINT_IMAGE = "printImage";
  private static final String PRINT_TEXT = "printText";

  private MethodChannel channel;
  private FlutterSunyardPrinterModule printerModule;
  // Printing blocks until the paper is out, so keep it off the UI thread.
  private final ExecutorService executor = Executors.newSingleThreadExecutor();
  private final Handler mainHandler = new Handler(Looper.getMainLooper());

  @Override
  public void onAttachedToEngine(@NonNull FlutterPluginBinding binding) {
    channel = new MethodChannel(binding.getBinaryMessenger(), "flutter_sunyard_printer");
    channel.setMethodCallHandler(this);
    printerModule = new FlutterSunyardPrinterModule();
    try {
      printerModule.initAidl(binding.getApplicationContext());
    } catch (Throwable t) {
      Log.e(TAG, "Printer init failed", t);
    }
  }

  @Override
  public void onMethodCall(@NonNull MethodCall call, @NonNull Result result) {
    final String method = call.method;
    if (!PRINT_TEXT.equals(method) && !PRINT_IMAGE.equals(method)) {
      result.notImplemented();
      return;
    }
    final String text = call.argument("text");
    final String base64 = call.argument("base64");

    executor.execute(() -> {
      String error;
      try {
        error = PRINT_TEXT.equals(method)
            ? printerModule.printText(text)
            : printerModule.printImage(base64);
      } catch (Throwable t) {
        Log.e(TAG, method + " crashed", t);
        error = t.getClass().getSimpleName() + ": " + t.getMessage();
      }
      final String finalError = error;
      mainHandler.post(() -> {
        if (finalError == null) {
          result.success(null);
        } else {
          result.error("PRINT_ERROR", finalError, null);
        }
      });
    });
  }

  @Override
  public void onDetachedFromEngine(@NonNull FlutterPluginBinding binding) {
    channel.setMethodCallHandler(null);
    executor.shutdown();
  }
}
