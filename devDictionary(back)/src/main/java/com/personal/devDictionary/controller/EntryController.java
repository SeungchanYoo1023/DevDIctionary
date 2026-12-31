package com.personal.devDictionary.controller;

import com.personal.devDictionary.common.Common;
import com.personal.devDictionary.common.EntrySourceType;
import com.personal.devDictionary.dto.DetailResponse;
import com.personal.devDictionary.dto.EntryPageResponse;
import com.personal.devDictionary.dto.EntryCountsResponse;
import com.personal.devDictionary.dto.EntryRequest;
import com.personal.devDictionary.dto.EntrySearchRequest;
import com.personal.devDictionary.service.EntryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/entry")
@RequiredArgsConstructor
public class EntryController {
    private final EntryService entryService;

    //단일 조회
    @GetMapping("/{entryId}")
    public ResponseEntity<DetailResponse> getEntry(
            @PathVariable Long entryId,
            @RequestParam EntrySourceType sourceType,
            HttpServletRequest request
    ) {
        Long userId = Common.getLoginUserId(request);

        DetailResponse response = entryService.searchEntry(entryId, sourceType, userId);
        return ResponseEntity.ok(response);
    }

    //검색 리스트 조회
    // 배너의 개인 통계는 현재 세션의 사용자만 조회합니다.
    @GetMapping("/counts")
    public ResponseEntity<EntryCountsResponse> getCounts(HttpServletRequest request) {
        return ResponseEntity.ok(entryService.getCounts(Common.getLoginUserId(request)));
    }

    @GetMapping
    public ResponseEntity<EntryPageResponse> getEntries(@ModelAttribute EntrySearchRequest request, HttpServletRequest httpServletRequest) {
        Long userId = Common.getLoginUserId(httpServletRequest);

        return ResponseEntity.ok(entryService.getEntries(request, userId));
    }

    // 개인 항목 등록
    @PostMapping("/new")
    public ResponseEntity<DetailResponse> createEntry(@RequestBody @Valid EntryRequest request, HttpServletRequest httpServletRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(entryService.createEntry(request, Common.getLoginUserId(httpServletRequest)));
    }

    //공용 항목 content 수정
    @PutMapping(value = "/{entryId}/content", consumes = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<DetailResponse> editContent(
            @PathVariable Long entryId,
            @RequestBody(required = false) String content,
            HttpServletRequest request
    ) {
        Long userId = Common.getLoginUserId(request);
        return ResponseEntity.ok(entryService.editContent(entryId, userId, content));
    }

    //개인 항목 수정
    @PutMapping("/{entryId}")
    public ResponseEntity<DetailResponse> updateEntry(
            @PathVariable Long entryId,
            @RequestBody @Valid EntryRequest request,
            HttpServletRequest httpServletRequest){
        return ResponseEntity.ok(entryService.updateEntry(entryId,request,Common.getLoginUserId(httpServletRequest)));
    }

    // 공용 항목 content 삭제
    @DeleteMapping("/{entryId}/deleteContent")
    public ResponseEntity<DetailResponse> deletePersonalContent(
            @PathVariable Long entryId,
            HttpServletRequest request
    ){
        return ResponseEntity.ok(entryService.deletePersonalContent(entryId,Common.getLoginUserId(request)));
    }

    // 개인 등록 항목 삭제
    @DeleteMapping("/{entryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUserEntry(@PathVariable Long entryId, HttpServletRequest request){
        entryService.deleteUserEntry(entryId,Common.getLoginUserId(request));
    }
}
