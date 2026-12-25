package com.personal.devDictionary.service;

import com.personal.devDictionary.dto.CategoryResponse;
import com.personal.devDictionary.entity.Category;
import com.personal.devDictionary.entity.User;
import com.personal.devDictionary.exception.ApiException;
import com.personal.devDictionary.repository.CategoryRepository;
import com.personal.devDictionary.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    // 사용자 정보를 확인하여 등록된 카테고리를 반환
    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategories(Long userId){
        List<CategoryResponse> list = new ArrayList<>();

        //로그인 유저 개인 카테고리 불러오기
        if(userId != null){
            User user = userRepository.findById(userId).orElse(null);

            if(user != null){
                List<Category> personal = categoryRepository.findByUserOrderByCreatedAtDescIdAsc(user);

                for(Category category: personal){
                    list.add(CategoryResponse.from(category));
                }
            }
        }

        List<Category> general = categoryRepository.findByUserIsNullOrderByIdAsc();

        for(Category category: general){
            list.add(CategoryResponse.from(category));
        }

        return list;
    }

    //로그인 유저 카테고리 등록
    @Transactional
    public void addCategory(String categoryName,Long userId){
        if (userId == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "LOGIN_REQUIRED", "로그인 후 이용 가능합니다.");
        }

        User user = userRepository.findById(userId).orElseThrow(
                ()-> new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "CANNOT FIND USER INFORMATION",
                        "유저 정보를 찾을수 없습니다."
                )
        );

        String name = checkNameCondition(categoryName);

        Category category = new Category(name, user);

        categoryRepository.save(category);
    }

    //등록 카테고리 이름변경
    @Transactional
    public void changeCategoryName(Long categoryId,String name, Long userId){
        Category category = checkCategoryOwner(categoryId,userId);

        String newName = checkNameCondition(name);

        category.setName(newName);

        categoryRepository.flush();
    }

    //등록 카테고리 삭제
    @Transactional
    public void deleteCategory(Long categoryId, Long userId){
        Category category = checkCategoryOwner(categoryId,userId);

        categoryRepository.delete(category);
    }

    //카테고리 소유자 확인
    private Category checkCategoryOwner(Long categoryId, Long userId){
        Category category = categoryRepository.findById(categoryId).orElseThrow(
                ()-> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CANNOT_FIND_CATEGORY_SOURCE",
                        "해당 카테고리를 찾을수 없습니다."
                )
        );

        // 공용 카테고리(user == null)는 일반 사용자가 수정하거나 삭제할 수 없다.
        if (userId == null || category.getUser() == null ||
                !category.getUser().getId().equals(userId)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "NO_PERMISSION",
                    "해당 카테고리에 대한 권한이 없습니다."
            );
        }

        return category;
    }

    //카테고리 이름 확인
    private String checkNameCondition(String categoryName){
        if (categoryName == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "카테고리 이름을 입력해주세요.");
        }
        String name = categoryName.trim();

        if(name.isEmpty()){
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "BAD_REQUEST",
                    "카테고리 이름을 입력해주시오"
            );
        }

        return name;
    }
}
