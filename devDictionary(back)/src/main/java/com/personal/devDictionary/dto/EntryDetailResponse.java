package com.personal.devDictionary.dto;

import com.personal.devDictionary.common.EntrySourceType;
import com.personal.devDictionary.entity.Entry;
import com.personal.devDictionary.entity.User_entry;

public record EntryDetailResponse(
        Long id,
        String title,
        String type,
        String description,
        String parameter,
        String returnValue,
        String content,
        Long subCategoryId,
        String subCategoryName,
        EntrySourceType sourceType
) {
    //공용
    public static EntryDetailResponse from(Entry entry){
        return new EntryDetailResponse(
                entry.getId(),
                entry.getTitle(),
                entry.getType(),
                entry.getDescription(),
                entry.getParameter(),
                entry.getReturn_value(),
                entry.getContent(),
                entry.getSubCategory().getId(),
                entry.getSubCategory().getName(),
                EntrySourceType.DEFAULT
        );
    }

    public static EntryDetailResponse from(Entry entry, String content){
        return new EntryDetailResponse(
                entry.getId(),
                entry.getTitle(),
                entry.getType(),
                entry.getDescription(),
                entry.getParameter(),
                entry.getReturn_value(),
                content,
                entry.getSubCategory().getId(),
                entry.getSubCategory().getName(),
                EntrySourceType.DEFAULT
        );
    }


    //개인
    public static EntryDetailResponse from(User_entry entry){
        return new EntryDetailResponse(
                entry.getId(),
                entry.getTitle(),
                entry.getType(),
                entry.getDescription(),
                entry.getParameter(),
                entry.getReturn_value(),
                entry.getContent(),
                entry.getSubCategory().getId(),
                entry.getSubCategory().getName(),
                EntrySourceType.PERSONAL
        );
    }
}
