package com.example.demo.service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

public final class ListQuery {
    private ListQuery() {
    }

    public record Result<T>(List<T> items, String sort, String direction) {
    }

    public static <T> Result<T> apply(List<T> items, String requestedSort, String requestedDirection,
                                      String defaultSort, Map<String, Comparator<T>> sortOptions,
                                      Predicate<T> filter) {
        String sort = sortOptions.containsKey(requestedSort) ? requestedSort : defaultSort;
        String direction = "desc".equalsIgnoreCase(requestedDirection) ? "desc" : "asc";
        Comparator<T> comparator = sortOptions.get(sort);
        if ("desc".equals(direction)) {
            comparator = comparator.reversed();
        }
        return new Result<>(items.stream().filter(filter).sorted(comparator).toList(), sort, direction);
    }

    public static boolean contains(String value, String filter) {
        return filter == null || filter.isBlank()
                || value != null && value.toLowerCase(Locale.ROOT).contains(filter.trim().toLowerCase(Locale.ROOT));
    }
}
