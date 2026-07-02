package com.mailblast.common.dto;

import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Paginated response wrapper.
 *
 * Usage: {@code PageResponse.from(repository.findAll(pageable))}
 */
@Getter
@Builder
public class PageResponse<T> {

    private final List<T> content;
    private final int     page;
    private final int     size;
    private final long    totalElements;
    private final int     totalPages;
    private final boolean last;
    private final boolean first;

    public static <T> PageResponse<T> from(Page<T> springPage) {
        return PageResponse.<T>builder()
            .content(springPage.getContent())
            .page(springPage.getNumber())
            .size(springPage.getSize())
            .totalElements(springPage.getTotalElements())
            .totalPages(springPage.getTotalPages())
            .last(springPage.isLast())
            .first(springPage.isFirst())
            .build();
    }
}
