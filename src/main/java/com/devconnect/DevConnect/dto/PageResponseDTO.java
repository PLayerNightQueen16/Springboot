package com.devconnect.DevConnect.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Generic wrapper for paginated API responses.
 * Hides Spring Data's Page internals from API consumers.
 *
 * @param <T> The type of content in each page (e.g., DeveloperResponse)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResponseDTO<T> {

    private List<T> content;

    private int page;

    private int size;

    private long totalElements;

    private boolean first;

    private boolean last;

    public static <T> PageResponseDTO<T> of(Page<T> pageData) {
        PageResponseDTO<T> response = new PageResponseDTO<>();
        response.content = pageData.getContent();
        response.page = pageData.getNumber();
        response.size = pageData.getSize();
        response.totalElements = pageData.getTotalElements();
        response.first = pageData.isFirst();
        response.last = pageData.isLast();
        return response;

    }
}
