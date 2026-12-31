package com.personal.devDictionary.dto;

// 비로그인 상태에서는 개인 항목과 즐겨찾기 수를 null로 반환합니다.
public record EntryCountsResponse(long defaultCount, Long personalCount, Long favoriteCount) {
}
