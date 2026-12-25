package com.personal.devDictionary.repository;

import com.personal.devDictionary.entity.Category;
import com.personal.devDictionary.entity.SubCategory;
import com.personal.devDictionary.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubCategoryRepository extends JpaRepository<SubCategory, Long> {

    List<SubCategory> findByCategoryAndUserIsNullOrderByIdAsc(Category category);

    List<SubCategory> findByCategoryAndUserOrderByCreatedAtDescIdDesc(Category category, User user);
}
