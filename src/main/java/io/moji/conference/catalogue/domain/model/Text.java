package io.moji.conference.catalogue.domain.model;

import io.moji.conference.catalogue.domain.exception.CatalogueException;

public final class Text {

  private Text() {
  }

  public static String required(String value, String field, int maxLength) {
    if (value == null || value.isBlank()) {
      throw new CatalogueException(field + " must not be blank");
    }
    String trimmed = value.strip();
    if (trimmed.length() > maxLength) {
      throw new CatalogueException(field + " must be at most " + maxLength + " characters");
    }
    return trimmed;
  }
}