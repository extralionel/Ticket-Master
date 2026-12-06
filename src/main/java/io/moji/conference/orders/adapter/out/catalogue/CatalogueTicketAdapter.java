package io.moji.conference.orders.adapter.out.catalogue;

import io.moji.conference.catalogue.api.CatalogueApi;
import io.moji.conference.catalogue.api.TicketTypeInfo;
import io.moji.conference.orders.application.port.out.TicketCatalogue;
import io.moji.conference.orders.application.port.out.TicketOffer;
import io.moji.conference.orders.domain.model.Money;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CatalogueTicketAdapter implements TicketCatalogue {

  private final CatalogueApi catalogueApi;

  public CatalogueTicketAdapter(CatalogueApi catalogueApi) {
    this.catalogueApi = catalogueApi;
  }

  @Override
  public List<TicketOffer> findOffers(UUID eventId, Set<UUID> ticketTypeIds) {
    return catalogueApi.findTicketTypes(eventId, ticketTypeIds).stream()
        .map(CatalogueTicketAdapter::toOffer)
        .toList();
  }

  private static TicketOffer toOffer(TicketTypeInfo info) {
    return new TicketOffer(info.ticketTypeId(), info.ticketTypeName(),
        new Money(info.price()), info.onSale());
  }
}
