package com.personal.devDictionary.dto;

import com.personal.devDictionary.entity.Categories;

public record CategoryResponse(
        Long id,
        String categoryName
) {
    public static CategoryResponse from(Categories category){
        return new CategoryResponse(category.getId(), category.getName());
    }
}
