package com.personal.devDictionary.dto;

import com.personal.devDictionary.entity.SubCategory;

public record SubCategoryResponse(
        Long id,
        String name,
        boolean personal
) {

    public static SubCategoryResponse from(SubCategory subCategory){
        // 조회 결과에는 공용과 로그인 사용자 소유의 세부 카테고리만 포함된다.
        return new SubCategoryResponse(subCategory.getId(), subCategory.getName(), subCategory.getUser() != null);
    }
}
