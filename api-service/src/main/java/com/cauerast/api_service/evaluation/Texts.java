package com.cauerast.api_service.evaluation;

import java.util.Locale;

final class Texts {

  private Texts() {
  }

  static String normalize(String text) {
    if (text == null) {
      return "";
    }
    return text.toLowerCase(Locale.ROOT)
            .replaceAll("\\s+", " ")
            .strip()
            .replaceAll("[.!?]+$", "");
  }
}