package io.moji.conference.catalogue.adapter.out.persistence;

import io.moji.conference.catalogue.application.port.in.query.EventSearchCriteria;
import io.moji.conference.catalogue.application.port.out.EventSearchPort;
import io.moji.conference.catalogue.application.readmodel.EventSummary;
import io.moji.conference.catalogue.application.readmodel.PageResult;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class EventSearchAdapter implements EventSearchPort {

  private final EntityManager entityManager;

  private static final String SELECT =
      "SELECT NEW io.moji.conference.catalogue.application.readmodel.EventSummary("
          + "e.id, e.name, e.startsAt, e.status, v.name, v.city) "
          + "FROM EventEntity e JOIN VenueEntity v ON v.id = e.venueId";

  public EventSearchAdapter(EntityManager entityManager) {
    this.entityManager = entityManager;
  }

  @Override
  public PageResult<EventSummary> search(EventSearchCriteria criteria) {
    Map<String, Object> params = new HashMap<>();
    String where = buildWhere(criteria, params);

    TypedQuery<EventSummary> query = entityManager
        .createQuery(SELECT + where + orderBy(criteria), EventSummary.class)
        .setFirstResult(criteria.page() * criteria.size())
        .setMaxResults(criteria.size());
    params.forEach(query::setParameter);

    List<EventSummary> content = query.getResultList();
    return new PageResult<>(content, criteria.page(), criteria.size(), countTotal(criteria, content, where, params));
  }

  private String buildWhere(EventSearchCriteria criteria, Map<String, Object> params) {
    StringBuilder where = new StringBuilder(" WHERE e.status = :status");
    params.put("status", criteria.status());

    if (hasText(criteria.city())) {
      where.append(" and lower(v.city) = :city");
      params.put("city", criteria.city().strip().toLowerCase(Locale.ROOT));
    }

    if (criteria.from() != null) {
      where.append(" and e.startsAt >= :from");
      params.put("from", criteria.from());
    }
    if (criteria.to() != null) {
      where.append(" and e.startsAt <= :to");
      params.put("to", criteria.to());
    }

    if (hasText(criteria.text())) {
      where.append(" and lower(e.name) like :text escape '\\'");
      params.put("text", "%" + escapeLike(criteria.text().strip().toLowerCase(Locale.ROOT)) + "%");
    }

    return where.toString();
  }

  // The column comes from an enum, never from user input. e.id is a tiebreaker:
  // without a unique last sort key, rows with equal values can jump between pages
  private String orderBy(EventSearchCriteria criteria) {
    String column = switch (criteria.sortBy()) {
      case STARTS_AT -> "e.startsAt";
      case NAME -> "e.name";
    };
    String direction = criteria.ascending() ? "asc" : "desc";
    return " ORDER BY " + column + " " + direction + ", e.id " + direction;
  }

  private long countTotal(EventSearchCriteria criteria, List<EventSummary> content,
      String where, Map<String, Object> params) {
    if (criteria.page() == 0 && content.size() < criteria.size()) {
      return content.size();
    }

    TypedQuery<Long> count = entityManager.createQuery("SELECT count(e) FROM EventEntity e "
        + "JOIN VenueEntity v ON v.id = e.venueId" + where, Long.class);
    params.forEach(count::setParameter);
    return count.getSingleResult();
  }

  // A user typing "%" or "_" must search for that character, not use it as a wildcard
  private static String escapeLike(String value) {
    return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
  }

  private boolean hasText(String value) {
    return value != null && !value.isBlank();
  }
}
