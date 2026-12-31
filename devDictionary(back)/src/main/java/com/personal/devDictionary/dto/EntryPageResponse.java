package com.personal.devDictionary.dto;

import java.util.List;

public record EntryPageResponse(
        List<EntryListResponse> content,
        boolean hasNext,
        long totalElements
) {
}
