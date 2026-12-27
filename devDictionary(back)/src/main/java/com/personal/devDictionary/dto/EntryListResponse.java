package com.personal.devDictionary.dto;

import com.personal.devDictionary.common.EntrySourceType;
import com.personal.devDictionary.entity.Entry;
import com.personal.devDictionary.entity.User_entry;

public record EntryListResponse(
        Long id,
        String title,
        String type,
        String description,
        Long subCategoryId,
        String subCategoryName,
        EntrySourceType sourceType
) {
    // 일반 Entry
    public static EntryListResponse from(Entry entry) {
        return new EntryListResponse(
                entry.getId(),
                entry.getTitle(),
                entry.getType(),
                entry.getDescription(),
                entry.getSubCategory().getId(),
                entry.getSubCategory().getName(),
                EntrySourceType.DEFAULT
        );
    }

    // 사용자 Entry
    public static EntryListResponse from(User_entry entry) {
        return new EntryListResponse(
                entry.getId(),
                entry.getTitle(),
                entry.getType(),
                entry.getDescription(),
                entry.getSubCategory().getId(),
                entry.getSubCategory().getName(),
                EntrySourceType.PERSONAL
        );
    }
}
