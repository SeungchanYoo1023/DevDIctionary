package com.personal.devDictionary.service;

import com.personal.devDictionary.dto.SubCategoryResponse;
import com.personal.devDictionary.entity.Category;
import com.personal.devDictionary.entity.SubCategory;
import com.personal.devDictionary.entity.User;
import com.personal.devDictionary.exception.ApiException;
import com.personal.devDictionary.repository.CategoryRepository;
import com.personal.devDictionary.repository.SubCategoryRepository;
import com.personal.devDictionary.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubCategoryService {
    private final SubCategoryRepository subCategoryRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    //조회
    @Transactional(readOnly = true)
    public List<SubCategoryResponse> getSubCategories(Long categoryId, Long userId) {
        Category category = checkCategory(categoryId);

        if(category.getUser() != null && !category.getUser().getId().equals(userId)){
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "NO_PERMISSION",
                    "해당 카테고리에 대한 권한이 없습니다."
            );
        }

        List<SubCategoryResponse> list = new ArrayList<>();

        if (userId != null) {
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                List<SubCategory> personal = subCategoryRepository.findByCategoryAndUserOrderByCreatedAtDescIdDesc(
                        category,
                        user
                );

                for(SubCategory subCategory: personal){
                    list.add(SubCategoryResponse.from(subCategory));
                }
            }
        }

        List<SubCategory> general = subCategoryRepository.findByCategoryAndUserIsNullOrderByIdAsc(category);

        for(SubCategory subCategory: general){
            list.add(SubCategoryResponse.from(subCategory));
        }

        return list;
    }

    //등록
    @Transactional
    public void addSubCategory(Long categoryId, String name, Long userId){
        Category category = checkCategory(categoryId);
        User user = checkUser(userId);

        // 공용 카테고리는 허용하되, 다른 사람의 개인 카테고리에는 등록 금지.
        if (category.getUser() != null &&
                !category.getUser().getId().equals(user.getId())) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "NO_PERMISSION",
                    "다른 사용자의 카테고리에 서브카테고리를 등록할 수 없습니다."
            );
        }

        String checkedName = checkNameCondition(name);

        SubCategory subCategory = new SubCategory(category,checkedName,user);

        subCategoryRepository.save(subCategory);
    }


    //수정
    @Transactional
    public void updateSubCategory(Long subCategoryId, String name, Long userId){
        SubCategory subCategory = findSubCategory(subCategoryId);

        User user = checkUser(userId);

        checkUserPermission(subCategory,user);

        String newName = checkNameCondition(name);

        subCategory.setName(newName);

        subCategoryRepository.flush();
    }

    //삭제
    @Transactional
    public void deleteSubCategory(Long subCategoryId, Long userId){
        SubCategory subCategory = findSubCategory(subCategoryId);

        User user = checkUser(userId);

        checkUserPermission(subCategory,user);

        subCategoryRepository.delete(subCategory);
    }

    // 등록할 이름 조건 확인
    private String checkNameCondition(String subCategoryName){
        if (subCategoryName == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "서브카테고리 이름을 입력해주세요.");
        }
        String name = subCategoryName.trim();

        if(name.isEmpty()){
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "BAD_REQUEST",
                    "카테고리 이름을 입력해주시오"
            );
        }

        return name;
    }

    //상위 카테고리 검사
    private Category checkCategory(Long categoryId){
        Category category = categoryRepository.findById(categoryId).orElseThrow(
                () -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CANNOT_FIND_TARGET_CATEGORY",
                        "상위 카테고리를 찾을 수 없습니다."
                )
        );

        return category;
    }

    //유저 검사
    private User checkUser(Long userId){
        if(userId == null){
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "LOGIN_REQUIRED",
                    "해당 기능은 로그인 후 이용 가능합니다."
            );
        }

        User user = userRepository.findById(userId).orElseThrow(
                ()-> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CANNOT_FIND_USER_INFO",
                        "유저 정보를 찾을 수 없습니다."
                )
        );

        return user;
    }

    //서브 카테고리 찾기
    private SubCategory findSubCategory(Long id){
        return subCategoryRepository.findById(id).orElseThrow(
                ()-> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CANNOT_FIND_TARGET",
                        "해당 서브 카테고리를 찾을 수 없습니다."
                )
        );
    }

    //해당 오브젝트에 대한 유저 권한 확이
    private void checkUserPermission(SubCategory subCategory, User user){
        // 공용 서브카테고리는 조회할 수 있지만 수정/삭제는 금지.
        if (subCategory.getUser() == null ||
                !subCategory.getUser().getId().equals(user.getId())) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN, "NO_PERMISSION", "해당 서브 카테고리에 대한 권한이 없습니다."
            );
        }

        // 하위 카테고리의 소유 관계도 일관되게 검사.
        Category parent = subCategory.getCategory();
        if (parent.getUser() != null &&
                !parent.getUser().getId().equals(user.getId())) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN, "NO_PERMISSION", "상위 카테고리에 대한 권한이 없습니다."
            );
        }
    }
}
