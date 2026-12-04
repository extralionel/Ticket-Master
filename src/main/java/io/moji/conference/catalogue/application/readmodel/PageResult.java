package io.moji.conference.catalogue.application.readmodel;

import java.util.List;

/** Our own page type, so the application layer does not depend on Spring Data. */
public record PageResult<T>(List<T> content, int page, int size, long totalElements) {

  public PageResult {
    content = List.copyOf(content);
  }

  public int totalPages() {
    return (int) Math.ceil((double) totalElements / size);
  }
}