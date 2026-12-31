package com.personal.devDictionary.dto;

import com.personal.devDictionary.common.EntrySourceType;
import com.personal.devDictionary.entity.Entry;
import com.personal.devDictionary.entity.User_entry;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;

public record EntryListResponse(
        Long id,
        String title,
        String type,
        String description,
        Long subCategoryId,
        String subCategoryName,
        EntrySourceType sourceType,
        boolean favorite,
        // 공용·개인 항목을 함께 정렬할 때만 사용합니다.
        @JsonIgnore LocalDateTime createdAt
) {
    // record는 값을 직접 바꿀 수 없어 즐겨찾기 표시만 바꾼 새 응답을 만듭니다.
    public EntryListResponse withFavorite(boolean value) {
        return new EntryListResponse(id, title, type, description, subCategoryId, subCategoryName, sourceType, value, createdAt);
    }

    // 일반 Entry
    public static EntryListResponse from(Entry entry) {
        return new EntryListResponse(
                entry.getId(),
                entry.getTitle(),
                entry.getType(),
                entry.getDescription(),
                entry.getSubCategory().getId(),
                entry.getSubCategory().getName(),
                EntrySourceType.DEFAULT,
                false,
                entry.getCreatedAt()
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
                EntrySourceType.PERSONAL,
                false,
                entry.getCreatedAt()
        );
    }
}
