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

    public PageResponseDTO() {
    }

    public PageResponseDTO(List<T> content, int page, int size, long totalElements, boolean first, boolean last) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.first = first;
        this.last = last;
    }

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

    public List<T> getContent() {
        return content;
    }

    public void setContent(List<T> content) {
        this.content = content;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }

    public boolean isFirst() {
        return first;
    }

    public void setFirst(boolean first) {
        this.first = first;
    }

    public boolean isLast() {
        return last;
    }

    public void setLast(boolean last) {
        this.last = last;
    }
}
