package com.yoevent.event_service.application.util;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Small helper to build a {@link Page} from an already-materialised list.
 * Used by list endpoints that page over collections whose underlying repository
 * does not (yet) expose a Pageable query. Defaults to page=0, size=20.
 */
public final class PageUtil {

    public static final int DEFAULT_SIZE = 20;

    private PageUtil() {
    }

    public static Pageable resolve(Integer page, Integer size) {
        int p = (page == null || page < 0) ? 0 : page;
        int s = (size == null || size < 1) ? DEFAULT_SIZE : size;
        return PageRequest.of(p, s);
    }

    public static <T> Page<T> paginate(List<T> all, Pageable pageable) {
        Pageable effective = pageable != null ? pageable : PageRequest.of(0, DEFAULT_SIZE);
        if (all == null || all.isEmpty()) {
            return new PageImpl<>(List.of(), effective, 0);
        }
        int from = (int) Math.min((long) effective.getPageNumber() * effective.getPageSize(), all.size());
        int to = (int) Math.min((long) from + effective.getPageSize(), all.size());
        return new PageImpl<>(all.subList(from, to), effective, all.size());
    }
}
