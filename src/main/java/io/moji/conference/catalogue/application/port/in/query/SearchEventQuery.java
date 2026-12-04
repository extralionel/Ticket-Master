package io.moji.conference.catalogue.application.port.in.query;

public interface SearchEventQuery {

  void find(EventSearchCriteria criteria);
}
