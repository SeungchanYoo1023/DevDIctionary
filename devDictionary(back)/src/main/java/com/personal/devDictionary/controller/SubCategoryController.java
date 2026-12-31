package com.personal.devDictionary.controller;

import com.personal.devDictionary.common.Common;
import com.personal.devDictionary.dto.SubCategoryRequest;
import com.personal.devDictionary.dto.SubCategoryResponse;
import com.personal.devDictionary.service.SubCategoryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subcategory")
@RequiredArgsConstructor
public class SubCategoryController {
    private final SubCategoryService subCategoryService;

    @GetMapping("/{categoryId}")
    public ResponseEntity<List<SubCategoryResponse>> getSubCategories(
            @PathVariable Long categoryId, HttpServletRequest request
    ){

        return ResponseEntity.ok(subCategoryService.getSubCategories(categoryId, Common.getLoginUserId(request)));
    }

    @PostMapping("/{categoryId}/new")
    @ResponseStatus(HttpStatus.CREATED)
    public SubCategoryResponse addSubCategory(@PathVariable Long categoryId,
                               @Valid @RequestBody SubCategoryRequest subCategoryRequest,
                               HttpServletRequest request
    ){
        return subCategoryService.addSubCategory(categoryId,subCategoryRequest.name(),Common.getLoginUserId(request));
    }

    @PutMapping("/{subcategoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateSubCategory(@PathVariable Long subcategoryId,
                                  @Valid @RequestBody SubCategoryRequest subCategoryRequest,
                                  HttpServletRequest request
    ){
        subCategoryService.updateSubCategory(subcategoryId,subCategoryRequest.name(),Common.getLoginUserId(request));
    }

    @DeleteMapping("/{subcategoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSubCategory(@PathVariable Long subcategoryId, HttpServletRequest request){
        Long userId = Common.requireLoginUserId(request);
        subCategoryService.deleteSubCategory(subcategoryId, userId);
    }
}
