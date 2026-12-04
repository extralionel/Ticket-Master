package io.moji.conference.catalogue.application.port.out;

import io.moji.conference.catalogue.application.port.in.query.EventSearchCriteria;
import io.moji.conference.catalogue.application.readmodel.EventSummary;
import io.moji.conference.catalogue.application.readmodel.PageResult;

public interface EventSearchPort {
  PageResult<EventSummary> search(EventSearchCriteria criteria);
}
