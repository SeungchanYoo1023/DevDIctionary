package com.personal.devDictionary.service;
/*
    *사용자는 Entry 테이블 수정에 대한 권한이 없음

    1. 엔트리 반환시에 퍼스널 엔트리에 유저 아이디와 엔트리 아이디가 둘 다 맞다면 퍼스널 엔트리의 컨텐트를 반환
    2. 퍼스너 엔트리 수정시에 수정할 엔트리와 유저 아이디가 테이블에 존재하는지 찾고 없다면 추가 저장, 있다면 해당 듀플를 수정
    3. 화면에 복구 버튼을 두어 서버에서 제공하는 내용으로 초기화 하게끔 delete를 부여. 유저 아이디 확인 필요

    검색 조건
    1. 카테고리가 All일 경우, 엔트리와 유저 아이디를 확인하여 퍼스널 엔트리 내용물 모두 반환
    2. 특정 카테고리에서 서브카테고리가 All라면 각 엔트리들의 서브카테고리를 확인하고
       그 서브카테고리의 카테고리ID를 확인하여 조건에 맞는 애들만 반환
    3. 서브카테고리가 특정 id로 선택 되었다면 각 엔트리들의 서브카테고리를 확인하여 반환

    필터 순서
    keyword -> subcategory -> category -> 전체

*/

import com.personal.devDictionary.repository.EntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EntryService {
    private final EntryRepository entryRepository;

}
