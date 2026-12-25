package com.personal.devDictionary.dto;

import com.personal.devDictionary.entity.Category;

public record CategoryResponse(
        Long id,
        String categoryName
) {
    public static CategoryResponse from(Category category){
        return new CategoryResponse(category.getId(), category.getName());
    }
}
