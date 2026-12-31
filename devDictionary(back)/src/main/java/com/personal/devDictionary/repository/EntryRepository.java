package com.personal.devDictionary.repository;

import com.personal.devDictionary.entity.Entry;
import com.personal.devDictionary.entity.SubCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.awt.print.Pageable;
import java.util.List;

@Repository
public interface EntryRepository extends JpaRepository<Entry, Long> {
    boolean existsBySubCategory_Id(Long subCategoryId);

    List<Entry> findBySubCategory_Category_Id(Long categoryId);

    @Query("""
            SELECT e FROM Entry e
            WHERE e.subCategory.category.id = :categoryId
              AND (
                  LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(e.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
              )
            """)
    List<Entry> searchByCategoryAndKeyword(
            @Param("categoryId") Long categoryId,
            @Param("keyword") String keyword);

    //세부 카테고리에 따라 내용물 반환
    List<Entry> findBySubCategory(SubCategory subCategory);

    //제목과 내용에서 검색어가 포함된 내용물 반환
    List<Entry> findByTitleContainingIgnoreCaseOrContentContainingIgnoreCase(String title, String content);

    //특정 세부카테고리의 검색어
    @Query("""
            SELECT e FROM Entry e
            WHERE e.subCategory.id = :subCategoryId
                AND(
                    LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(e.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
            """)
    List<Entry> searchBySubCategoryAndKeyword(
            @Param("subCategoryId") Long subCategoryId,
            @Param("keyword") String keyword);


}
