package com.personal.devDictionary.dto;

import com.personal.devDictionary.entity.Category;

public record CategoryResponse(
        Long id,
        String categoryName,
        boolean personal
) {
    public static CategoryResponse from(Category category){
        // 서비스에서 공용과 본인 카테고리만 조회하므로 소유자가 있으면 삭제 버튼을 표시합니다.
        boolean personal = category.getUser() != null;
        return new CategoryResponse(category.getId(), category.getName(), personal);
    }
}
