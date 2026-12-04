package io.moji.conference.catalogue.application.service;

import io.moji.conference.catalogue.application.port.in.query.EventSearchCriteria;
import io.moji.conference.catalogue.application.port.in.query.SearchEventQuery;
import io.moji.conference.catalogue.application.port.out.EventSearchPort;
import io.moji.conference.catalogue.application.readmodel.EventSummary;
import io.moji.conference.catalogue.application.readmodel.PageResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EventSearchService implements SearchEventQuery {

  private final EventSearchPort searchPort;

  public EventSearchService(EventSearchPort searchPort) {
    this.searchPort = searchPort;
  }

  @Override
  public PageResult<EventSummary> search(EventSearchCriteria criteria) {
    return searchPort.search(criteria);
  }
}