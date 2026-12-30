package com.personal.devDictionary.repository;

import com.personal.devDictionary.entity.Favorite;
import com.personal.devDictionary.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite,Long> {
    boolean existsByEntry_IdAndUser_Id(Long entryId, Long userId);
    Favorite findByEntry_IdAndUser_Id(Long entryId, Long userId);

    boolean existsByUserEntry_IdAndUser_Id(Long entryId, Long userId);
    Favorite findByUserEntry_IdAndUser_Id(Long entryId, Long userId);

    @Query("""
    SELECT f FROM Favorite f
    LEFT JOIN f.entry e
    LEFT JOIN f.userEntry ue
    WHERE (
        e.subCategory.id = :subCategoryId
        OR ue.subCategory.id = :subCategoryId
    )
    AND f.user.id = :userId
    """)
    Page<Favorite> searchBySubCategory(
            @Param("subCategoryId") Long subCategoryId,
            @Param("userId") Long userId,
            Pageable pageable
    );

    @Query("""
    SELECT f FROM Favorite f
    LEFT JOIN f.entry e
    LEFT JOIN f.userEntry ue
    WHERE f.user.id = :userId
    """)
    Page<Favorite> findAllFavorites(
            @Param("userId") Long userId,
            Pageable pageable
    );
}
