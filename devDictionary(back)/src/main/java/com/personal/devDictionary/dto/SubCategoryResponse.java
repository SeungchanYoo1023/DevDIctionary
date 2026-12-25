package com.personal.devDictionary.dto;

import com.personal.devDictionary.entity.SubCategory;

public record SubCategoryResponse(
        Long id,
        String name
) {

    public static SubCategoryResponse from(SubCategory subCategory){
        return new SubCategoryResponse(subCategory.getId(), subCategory.getName());
    }
}
