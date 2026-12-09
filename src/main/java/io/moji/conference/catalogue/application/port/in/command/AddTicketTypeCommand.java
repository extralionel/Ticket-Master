package io.moji.conference.catalogue.application.port.in.command;

import io.moji.conference.catalogue.domain.id.EventId;
import io.moji.conference.catalogue.domain.model.Money;
import io.moji.conference.catalogue.domain.model.Quota;

public record AddTicketTypeCommand(EventId eventId, String name, Money price, Quota quota, Actor actor) {
}