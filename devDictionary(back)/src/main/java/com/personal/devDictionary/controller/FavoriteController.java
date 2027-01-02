package com.personal.devDictionary.controller;

import com.personal.devDictionary.common.Common;
import com.personal.devDictionary.common.EntrySourceType;
import com.personal.devDictionary.dto.EntryPageResponse;
import com.personal.devDictionary.service.FavoriteService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/favorite")
@RequiredArgsConstructor
public class FavoriteController {
    private final FavoriteService favoriteService;

    // 사용자 번호는 요청 파라미터 대신 로그인 세션에서 확인합니다.
    @GetMapping("/subcategories")
    public List<Long> getFavoriteSubcategoryIds(HttpServletRequest request) {
        return favoriteService.getFavoriteSubcategoryIds(Common.getLoginUserId(request));
    }

    @GetMapping
    public ResponseEntity<EntryPageResponse> getFavorite(
            @RequestParam(defaultValue = "latest") String sort,
            @RequestParam(required = false) Long subCategoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            HttpServletRequest request
    ) {
        return ResponseEntity.ok(
                favoriteService.getFavorites(subCategoryId, Common.getLoginUserId(request), page, sort, keyword));
    }

    @PostMapping("/{entryId}")
    @ResponseStatus(HttpStatus.CREATED)
    public void addFavorite(
            @PathVariable Long entryId,
            @RequestParam EntrySourceType entrySourceType,
            HttpServletRequest request
    ) {
        favoriteService.addFavorite(entryId,entrySourceType,Common.getLoginUserId(request));
    }

    @DeleteMapping("/{entryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFavorite(
            @PathVariable Long entryId,
            @RequestParam EntrySourceType entrySourceType,
            HttpServletRequest request
    ){
        favoriteService.deleteFavorite(entryId,entrySourceType,Common.getLoginUserId(request));
    }
}
