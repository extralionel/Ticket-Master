package io.moji.conference.catalogue.domain;

import io.moji.conference.catalogue.domain.id.TicketTypeId;
import io.moji.conference.catalogue.domain.model.Money;
import io.moji.conference.catalogue.domain.model.Quota;
import io.moji.conference.catalogue.domain.model.Text;
import java.util.Objects;

public class TicketType {

  private final TicketTypeId id;
  private final String name;
  private final Money price;
  private final Quota quota;

  private TicketType(TicketTypeId id, String name, Money price, Quota quota) {
    this.id = Objects.requireNonNull(id, "Ticket type id must not be null");
    this.name = Text.required(name, "Ticket type name", 50);
    this.price = Objects.requireNonNull(price, "Ticket type price must not be null");
    this.quota = Objects.requireNonNull(quota, "Ticket type quota must not be null");
  }

  /**
   * Package-private: only Event creates new ticket types.
   */
  static TicketType create(String name, Money price, Quota quota) {
    return new TicketType(TicketTypeId.newId(), name, price, quota);
  }

  /**
   * Rebuilds an existing ticket type; it only becomes part of an Event through Event.reconstitute.
   */
  public static TicketType reconstitute(TicketTypeId id, String name, Money price, Quota quota) {
    return new TicketType(id, name, price, quota);
  }

  public TicketTypeId id() {
    return id;
  }

  public String name() {
    return name;
  }

  public Money price() {
    return price;
  }

  public Quota quota() {
    return quota;
  }
}
