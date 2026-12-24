package com.personal.devDictionary.repository;

import com.personal.devDictionary.entity.Categories;
import com.personal.devDictionary.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Categories, Long> {
    // 개인 카테고리: 최근 생성순
    List<Categories> findByUsersOrderByCreatedAtDescIdAsc(Users user);

    // 기본 카테고리: ID 오름차순
    List<Categories> findByUsersIsNullOrderByIdAsc();
}
