package com.personal.devDictionary.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubCategoryRequest(
        @NotBlank(message = "서브 카테고리 이름을 넣어주세요")
        @Size(max = 20, message = "이름은 최대 20자 까지 가능합니다")
        String name
) {
}
