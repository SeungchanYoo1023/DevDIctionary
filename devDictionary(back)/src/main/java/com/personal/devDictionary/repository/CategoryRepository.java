package com.personal.devDictionary.repository;

import com.personal.devDictionary.entity.Category;
import com.personal.devDictionary.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    // 개인 카테고리: 최근 생성순
    List<Category> findByUserOrderByCreatedAtDescIdAsc(User user);

    // 기본 카테고리: ID 오름차순
    List<Category> findByUserIsNullOrderByIdAsc();
}
