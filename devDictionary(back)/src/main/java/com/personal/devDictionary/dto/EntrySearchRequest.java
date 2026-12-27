package com.personal.devDictionary.dto;

public record EntrySearchRequest(
        Long categoryId,
        Long subCategoryId,
        String keyword,
        Integer page,
        String sort
) {
}
