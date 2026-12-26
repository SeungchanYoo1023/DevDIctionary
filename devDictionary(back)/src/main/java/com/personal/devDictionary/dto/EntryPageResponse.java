package com.personal.devDictionary.dto;

import java.util.List;

public record EntryPageResponse(
        List<EntryListResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
}
