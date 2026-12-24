package com.personal.devDictionary.service;

import com.personal.devDictionary.dto.CategoryResponse;
import com.personal.devDictionary.entity.Categories;
import com.personal.devDictionary.entity.Users;
import com.personal.devDictionary.exception.ApiException;
import com.personal.devDictionary.repository.CategoryRepository;
import com.personal.devDictionary.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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
            Users user = userRepository.findById(userId).orElse(null);

            if(user != null){
                List<Categories> personal = categoryRepository.findByUsersOrderByCreatedAtDescIdAsc(user);

                for(Categories category: personal){
                    list.add(CategoryResponse.from(category));
                }
            }
        }

        List<Categories> general = categoryRepository.findByUsersIsNullOrderByIdAsc();

        for(Categories category: general){
            list.add(CategoryResponse.from(category));
        }

        return list;
    }

    //로그인 유저 카테고리 등록
    @Transactional
    public void addCategory(String categoryName,Long userId){
        Users user = userRepository.findById(userId).orElseThrow(
                ()-> new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "CANNOT FIND USER INFORMATION",
                        "유저 정보를 찾을수 없습니다."
                )
        );

        String name = categoryName.trim();

        if(name.isEmpty()){
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "BAD_REQUEST",
                    "카테고리 이름을 입력해주시오"
            );
        }

        Categories category = new Categories(name, user);

        categoryRepository.save(category);
    }
}
