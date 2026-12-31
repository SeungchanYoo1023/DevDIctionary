package com.personal.devDictionary.controller;

import com.personal.devDictionary.common.Common;
import com.personal.devDictionary.dto.CategoryRequest;
import com.personal.devDictionary.dto.CategoryResponse;
import com.personal.devDictionary.exception.ApiException;
import com.personal.devDictionary.service.CategoryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    @GetMapping
    public List<CategoryResponse> getCategories(HttpServletRequest request){
        Long userId = Common.getLoginUserId(request);

        return categoryService.getCategories(userId);
    }

    @PostMapping("/new")
    @ResponseStatus(HttpStatus.CREATED)
    public void addCategory(@RequestBody @Valid CategoryRequest request, HttpServletRequest httpServletRequest){
        Long userId = Common.getLoginUserId(httpServletRequest);
        if(userId == null){
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "UNAUTHENTICATED",
                    "로그인 후 이용해주십시오"
            );
        }

        categoryService.addCategory(request.name(),userId);
    }

    //수정
    @PutMapping("/{categoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeCategory(@Valid @RequestBody CategoryRequest request,
                               @PathVariable Long categoryId,
                               HttpServletRequest httpServletRequest){
        Long userId = Common.getLoginUserId(httpServletRequest);

        categoryService.changeCategoryName(categoryId, request.name(), userId);
    }

    //삭제
    @DeleteMapping("/{categoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long categoryId,
                               HttpServletRequest httpServletRequest){
        // 세션이 없으면 401, 로그인했지만 소유자가 다르면 서비스에서 403을 반환합니다.
        Long userId = Common.requireLoginUserId(httpServletRequest);
        categoryService.deleteCategory(categoryId, userId);
    }
}
