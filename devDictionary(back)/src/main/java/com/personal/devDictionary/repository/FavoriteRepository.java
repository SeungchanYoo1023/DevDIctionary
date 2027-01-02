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
import java.util.Set;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite,Long> {
    long countByUser_Id(Long userId);

    // 48개씩 나누기 전의 전체 즐겨찾기에서 공용·개인 항목의 세부 카테고리 번호를 한 번씩만 조회합니다.
    @Query("""
        SELECT DISTINCT COALESCE(e.subCategory.id, ue.subCategory.id)
        FROM Favorite f
        LEFT JOIN f.entry e
        LEFT JOIN f.userEntry ue
        WHERE f.user.id = :userId
        """)
    List<Long> findFavoriteSubcategoryIds(@Param("userId") Long userId);

    // 개인 항목 한 개를 삭제할 때와 세부 카테고리 전체를 삭제할 때 각각 사용합니다.
    void deleteByUserEntry_Id(Long entryId);
    void deleteByUserEntry_IdIn(List<Long> entryIds);

    // 화면에 표시할 ID 중 현재 사용자가 즐겨찾기한 ID만 가져옵니다.
    @Query("select f.entry.id from Favorite f where f.user.id = :userId and f.entry.id in :ids")
    Set<Long> findDefaultFavoriteIds(@Param("userId") Long userId, @Param("ids") List<Long> ids);

    @Query("select f.userEntry.id from Favorite f where f.user.id = :userId and f.userEntry.id in :ids")
    Set<Long> findPersonalFavoriteIds(@Param("userId") Long userId, @Param("ids") List<Long> ids);

    boolean existsByEntry_IdAndUser_Id(Long entryId, Long userId);
    Favorite findByEntry_IdAndUser_Id(Long entryId, Long userId);

    boolean existsByUserEntry_IdAndUser_Id(Long entryId, Long userId);
    Favorite findByUserEntry_IdAndUser_Id(Long entryId, Long userId);

    // 즐겨찾기는 공용 또는 개인 항목 한쪽만 참조합니다.
    // COALESCE는 값이 있는 쪽을 선택하고 LOCATE는 검색어가 나타나는 위치를 반환합니다.
    @Query("""
    SELECT f FROM Favorite f
    LEFT JOIN f.entry e
    LEFT JOIN f.userEntry ue
    WHERE f.user.id = :userId
      AND (:subCategoryId IS NULL OR e.subCategory.id = :subCategoryId OR ue.subCategory.id = :subCategoryId)
      AND (:keyword IS NULL
        OR LOCATE(LOWER(:keyword), LOWER(COALESCE(e.title, ue.title))) > 0
        OR LOCATE(LOWER(:keyword), LOWER(COALESCE(e.content, ue.content))) > 0)
    """)
    Page<Favorite> searchFavorites(
            @Param("userId") Long userId,
            @Param("subCategoryId") Long subCategoryId,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}
