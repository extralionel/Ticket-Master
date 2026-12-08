package io.moji.conference.inventory.application.service;

public enum LockingStrategy {
  OPTIMISTIC,
  PESSIMISTIC,
  ATOMIC
}
