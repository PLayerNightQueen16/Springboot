package com.devconnect.DevConnect.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Generic wrapper for paginated API responses.
 * Hides Spring Data's Page internals from API consumers.
 *
 * @param <T> The type of content in each page (e.g., DeveloperResponse)
 */
public class PageResponseDTO<T> {

    private List<T> content;

    private int page;

    private int size;

    private long totalElements;

    private boolean first;

    private boolean last;

    public PageResponseDTO() {}

    public static PageResponseDTO<T> of(Page<T> pageData) {

    }
}
