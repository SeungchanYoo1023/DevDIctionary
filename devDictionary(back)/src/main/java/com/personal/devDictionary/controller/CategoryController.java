package com.personal.devDictionary.controller;

import com.personal.devDictionary.dto.CategoryRequest;
import com.personal.devDictionary.dto.CategoryResponse;
import com.personal.devDictionary.exception.ApiException;
import com.personal.devDictionary.service.CategoryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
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
        Long userId = verifyUser(request);

        return categoryService.getCategories(userId);
    }

    @PostMapping("/new")
    public void addCategory(@RequestBody @Valid CategoryRequest request, HttpServletRequest httpServletRequest){
        Long userId = verifyUser(httpServletRequest);
        if(userId == null){
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "UNAUTHENTICATED",
                    "로그인 후 이용해주십시오"
            );
        }

        categoryService.addCategory(request.name(),userId);
    }

    private Long verifyUser(HttpServletRequest request){
        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }

        return (Long) session.getAttribute("LOGIN_USER_ID");
    }
}
