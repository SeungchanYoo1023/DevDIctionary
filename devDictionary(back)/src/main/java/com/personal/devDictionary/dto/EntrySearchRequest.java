package com.personal.devDictionary.dto;

public record EntrySearchRequest(
        Long categoryId,
        Long subCategoryId,
        String keyword,
        Integer page,
        String sort,
        // 내 사전에서만 true로 전달합니다. 생략하면 공용과 개인 항목을 함께 조회합니다.
        Boolean personalOnly
) {
    public EntrySearchRequest {
        if (page == null) {
            page = 0;
        }

        if (sort == null || sort.isBlank()) {
            sort = "latest";
        }
    }
}
