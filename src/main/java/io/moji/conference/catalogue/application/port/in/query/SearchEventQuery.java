package io.moji.conference.catalogue.application.port.in.query;

import io.moji.conference.catalogue.application.readmodel.EventSummary;
import io.moji.conference.catalogue.application.readmodel.PageResult;

public interface SearchEventQuery {

  PageResult<EventSummary> search(EventSearchCriteria criteria);
}
