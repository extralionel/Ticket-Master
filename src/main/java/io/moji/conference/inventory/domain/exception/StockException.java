package io.moji.conference.inventory.domain.exception;

public class StockException extends RuntimeException {

  public StockException(String message) {
    super(message);
  }
}