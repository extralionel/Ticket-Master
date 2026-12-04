package io.moji.conference.catalogue.application.port.out;

import io.moji.conference.catalogue.application.port.in.query.SearchEventQuery;
import io.moji.conference.catalogue.domain.Event;
import org.springframework.data.domain.Page;

public interface EventSearchPort {
  Page<Event> search(SearchEventQuery query);
}
