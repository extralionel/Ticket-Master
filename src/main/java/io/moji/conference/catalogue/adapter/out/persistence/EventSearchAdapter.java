package io.moji.conference.catalogue.adapter.out.persistence;

import io.moji.conference.catalogue.adapter.out.persistence.repository.SpringDataEventRepository;
import io.moji.conference.catalogue.application.port.in.query.SearchEventQuery;
import io.moji.conference.catalogue.application.port.out.EventSearchPort;
import io.moji.conference.catalogue.domain.Event;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class EventSearchAdapter implements EventSearchPort {

  private final SpringDataEventRepository repository;

  public EventSearchAdapter(SpringDataEventRepository repository) {
    this.repository = repository;
  }

  @Override
  public Page<Event> search(SearchEventQuery query) {
    return null;
  }
}
