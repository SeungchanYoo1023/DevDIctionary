package com.personal.devDictionary.repository;

import com.personal.devDictionary.entity.Category;
import com.personal.devDictionary.entity.SubCategory;
import com.personal.devDictionary.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubCategoryRepository extends JpaRepository<SubCategory, Long> {

    // 삭제 작업이 끝날 때까지 같은 세부 카테고리의 다른 삭제 요청은 기다립니다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select sub from SubCategory sub where sub.id = :id")
    Optional<SubCategory> findByIdForUpdate(@Param("id") Long id);

    List<SubCategory> findAllByCategory_Id(Long categoryId);

    List<SubCategory> findByCategoryAndUserIsNullOrderByIdAsc(Category category);

    List<SubCategory> findByCategoryAndUserOrderByCreatedAtDescIdDesc(Category category, User user);
}
