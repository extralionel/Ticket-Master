package io.moji.conference.catalogue.application.port.in.usecase;

import io.moji.conference.catalogue.application.port.in.AddTicketTypeCommand;
import io.moji.conference.catalogue.domain.TicketType;

public interface AddTicketTypeUseCase {
  TicketType addTicketType(AddTicketTypeCommand command);
}
