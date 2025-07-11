package com.klm.weather.util;

import com.klm.weather.model.Weather;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Set;

public class WeatherSpecUtil {
    public static Specification<Weather> hasDate(LocalDate date) {
        return (root, query, builder) -> builder.equal(root.get("date"), date);

    }

    public static Specification<Weather> hasCityInIgnoreCase(Set<String> cities) {
        return (root, query, builder) -> {
            Expression<String> cityLower = builder.lower(root.get("city"));
            CriteriaBuilder.In<String> inClause = builder.in(cityLower);
            cities.forEach(city -> inClause.value(city.toLowerCase()));
            return inClause;
        };
    }
}
