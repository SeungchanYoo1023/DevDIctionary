package com.personal.devDictionary.repository;

import com.personal.devDictionary.entity.SubCategory;
import com.personal.devDictionary.entity.User;
import com.personal.devDictionary.entity.User_entry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserEntryRepository extends JpaRepository<User_entry, Long> {
    long countByUser_Id(Long userId);

    boolean existsBySubCategory_Id(Long subCategoryId);

    List<User_entry> findBySubCategory_Category_IdAndUser_IdOrderByIdDesc(Long subCategoryCategoryId, Long userId);

    @Query("""
            SELECT e FROM User_entry e
            WHERE e.subCategory.category.id = :categoryId
                AND e.user.id = :userId
                AND (
                  LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(e.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
              )
            ORDER BY e.id DESC
            """)
    List<User_entry> searchByCategoryAndKeywordOrderByIdDesc(
            @Param("categoryId") Long categoryId,
            @Param("keyword") String keyword,
            @Param("userId") Long userId
    );

    List<User_entry> findBySubCategoryAndUser_IdOrderByIdDesc(SubCategory subCategory, Long userId);

    //제목과 내용에서 검색어가 포함된 내용물 반환
    @Query("""
            SELECT e FROM User_entry e
            WHERE e.user.id = :userId
                AND(
                    LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(e.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
            ORDER BY e.id DESC
            """)
    List<User_entry> searchByKeyword(
            @Param("keyword") String keyword,
            @Param("userId") Long userId
    );

    //특정 세부 카테고리의 검색어
    @Query("""
            SELECT e FROM User_entry e
            WHERE e.subCategory.id = :subCategoryId
                AND e.user.id = :userId
                AND(
                    LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(e.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
            ORDER BY e.id DESC
            """)
    List<User_entry> searchBySubCategoryAndKeywordOrderByIdDesc(
            @Param("subCategoryId") Long subCategoryId,
            @Param("keyword") String keyword,
            @Param("userId") Long userId
    );

    List<User_entry> findByUser_IdOrderByIdDesc(Long userId);
}

