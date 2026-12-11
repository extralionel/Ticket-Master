package io.moji.conference.payments.application.exception;

public class TransientGatewayFailure extends RuntimeException {
  public TransientGatewayFailure(String message) {
    super(message);
  }
}