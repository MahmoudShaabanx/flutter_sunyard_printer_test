package com.freelogic.flutter_sunyard_printer;

import android.content.Context;
import android.util.Log;

import com.socsi.smartposapi.DeviceMaster;
import com.socsi.smartposapi.printer.Align;
import com.socsi.smartposapi.printer.FontLattice;
import com.socsi.smartposapi.printer.FontType;
import com.socsi.smartposapi.printer.PrintRespCode;
import com.socsi.smartposapi.printer.Printer2;
import com.socsi.smartposapi.printer.TextEntity;

import com.freelogic.flutter_sunyard_printer.utils.Base64Utils;
import com.freelogic.flutter_sunyard_printer.utils.BitmapUtil;

public class FlutterSunyardPrinterModule {
  private static final String TAG = "SunyardPrinter";

  private Context context;
  private final FontType mCh = FontType.SIMSUM, mEn = FontType.SIMSUM;

  public void initAidl(Context context) {
    this.context = context;
    DeviceMaster.getInstance().init(context);
  }

  private Printer2 printer() {
    return Printer2.getInstance();
  }

  public void feedPaper(int lines) {
    printer().appendTakePaper(Printer2.FEEDING_PAPER, lines);
  }

  /** Returns null on success, or an error message. */
  public String printImage(String base64) {
    if (base64 == null) return "No image data";
    byte[] bytes = Base64Utils.decode(base64);
    printer().appendImage(BitmapUtil.convertToThumb(bytes, 280), Align.CENTER);
    feedPaper(5);
    return check(printer().startPrint());
  }

  /** Returns null on success, or an error message. */
  public String printText(String text) {
    if (text == null) return "No text";
    printer().appendTextEntity2(new TextEntity(text, null, false, null));
    feedPaper(3);
    return check(printer().startPrint());
  }

  public void printLine() {
    appendTextEntity("-------------------------------");
  }

  private String check(PrintRespCode code) {
    Log.i(TAG, "startPrint -> " + code);
    if (code == PrintRespCode.Print_Success) return null;
    if (code == PrintRespCode.Printer_PaperLack) return "Printer is out of paper (" + code + ")";
    return "Print failed (" + code + ")";
  }

  private int appendTextEntity(String str) {
    return printer().appendTextEntity2(
        new TextEntity(str, mCh, mEn, FontLattice.TWENTY_FOUR, false, Align.LEFT, true));
  }
}
