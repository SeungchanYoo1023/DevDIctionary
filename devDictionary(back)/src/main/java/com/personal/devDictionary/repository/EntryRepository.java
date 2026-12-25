package com.personal.devDictionary.repository;

import com.personal.devDictionary.entity.Entry;
import com.personal.devDictionary.entity.SubCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.awt.print.Pageable;
import java.util.List;

@Repository
public interface EntryRepository extends JpaRepository<Entry, Long> {
    //서브 카테고리에 따라 내용물 반환
    List<Entry> findBySubCategory(SubCategory subCategory, Pageable pageable);

    //제목과 내용에서 검색어가 포함된 내용물 반환
    List<Entry> findByTitleContainingIgnoreCaseOrContentContainingIgnoreCase(String title, String content, Pageable pageable);
}
