package com.personal.devDictionary.dto;

import com.personal.devDictionary.common.EntrySourceType;
import com.personal.devDictionary.entity.Entry;
import com.personal.devDictionary.entity.Personal_entry;

public record PersonalEntryDetailResponse(
        Long id,
        String title,
        String type,
        String description,
        String parameter,
        String returnValue,
        Long personalEntryId,
        String content,
        Long subCategoryId,
        String subCategoryName,
        EntrySourceType sourceType
)implements DetailResponse {
    public static PersonalEntryDetailResponse from(Entry entry, Personal_entry personalEntry){
        return new PersonalEntryDetailResponse(
                entry.getId(),
                entry.getTitle(),
                entry.getType(),
                entry.getDescription(),
                entry.getParameter(),
                entry.getReturn_value(),
                personalEntry.getId(),
                personalEntry.getContent(),
                entry.getSubCategory().getId(),
                entry.getSubCategory().getName(),
                EntrySourceType.DEFAULT
        );
    }
}
