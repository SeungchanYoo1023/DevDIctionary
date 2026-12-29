package com.personal.devDictionary.dto;

public record EntrySearchRequest(
        Long categoryId,
        Long subCategoryId,
        String keyword,
        Integer page,
        String sort
) {
    public EntrySearchRequest {
        if (page == null) {
            page = 0;
        }

        if (sort == null || sort.isBlank()) {
            sort = "current";
        }
    }
}
