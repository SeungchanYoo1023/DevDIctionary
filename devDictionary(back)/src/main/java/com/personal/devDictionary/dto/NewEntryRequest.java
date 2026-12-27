package com.personal.devDictionary.dto;

import com.personal.devDictionary.entity.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NewEntryRequest(
        @NotBlank(message = "카테고리를 선택해주세요")
        Long categoryId,
        @NotBlank(message = "세부 카테고리를 선택해주세요")
        Long subCategoryId,
        @NotBlank(message = "항목 이름을 넣어주세요")
        @Size(max = 200)
        String title,
        @NotBlank(message = "종류를 선택해주세요")
        String type,
        String description,
        String parameter,
        String returnValue,
        String content
) {
}
