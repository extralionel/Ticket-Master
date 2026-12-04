package io.moji.conference.catalogue.domain.model;

import io.moji.conference.catalogue.domain.exception.CatalogueException;

public record Quota(int value) {
  public Quota {
    if (value <= 0) {
      throw new CatalogueException("Quota must be greater than 0: " + value);
    }
  }
}
