package io.moji.conference.catalogue.domain;

import java.math.BigDecimal;

public class TicketType {
  private TicketTypeId id;
  private EventId eventId;
  private String name;
  private BigDecimal price;
  private Integer quota;
}
