package com.personal.devDictionary.service;

import com.personal.devDictionary.common.EntrySourceType;
import com.personal.devDictionary.dto.*;
import com.personal.devDictionary.entity.*;
import com.personal.devDictionary.exception.ApiException;
import com.personal.devDictionary.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/*
        *사용자는 Entry 테이블 수정에 대한 권한이 없음

    1. 엔트리 반환시에 퍼스널 엔트리에 유저 아이디와 엔트리 아이디가 둘 다 맞다면 퍼스널 엔트리의 컨텐트를 반환
    2. 퍼스너 엔트리 수정시에 수정할 엔트리와 유저 아이디가 테이블에 존재하는지 찾고 없다면 추가 저장, 있다면 해당 듀플를 수정
    3. 화면에 복구 버튼을 두어 서버에서 제공하는 내용으로 초기화 하게끔 delete를 부여. 유저 아이디 확인 필요

    검색 조건
        1. 카테고리가 All일 경우, 엔트리와 유저 아이디를 확인하여 퍼스널 엔트리 내용물 모두 반환
        2. 특정 카테고리에서 세부카테고리가 All라면 각 엔트리들의 세부카테고리를 확인하고
            그 세부카테고리의 카테고리ID를 확인하여 조건에 맞는 애들만 반환
        3. 세부카테고리가 특정 id로 선택 되었다면 각 엔트리들의 세부카테고리를 확인하여 반환

*/

@Service
@RequiredArgsConstructor
public class EntryService {
    private final EntryRepository entryRepository;
    private final UserEntryRepository userEntryRepository;
    private final CategoryRepository categoryRepository;
    private final SubCategoryRepository subCategoryRepository;
    private final PersonalEntryRepository personalEntryRepository;
    private final UserRepository userRepository;
    private final FavoriteRepository favoriteRepository;

    // 배너는 검색어나 카테고리와 관계없이 전체 항목 수를 표시합니다.
    public EntryCountsResponse getCounts(Long userId) {
        long defaultCount = entryRepository.count();
        if (userId == null) {
            return new EntryCountsResponse(defaultCount, null, null);
        }
        long personalCount = userEntryRepository.countByUser_Id(userId);
        long favoriteCount = favoriteRepository.countByUser_Id(userId);
        return new EntryCountsResponse(defaultCount, personalCount, favoriteCount);
    }

    //==============================단일 조회==============================
    @Transactional(readOnly = true)
    public DetailResponse searchEntry(Long entryId, EntrySourceType sourceType, Long userId) {
        // 1. 기본 Entry 조회
        if (sourceType == EntrySourceType.DEFAULT) {
            Entry entry = entryRepository.findById(entryId)
                    .orElseThrow(() -> new ApiException(
                            HttpStatus.NOT_FOUND,
                            "NOT_EXIST",
                            "해당 항목을 찾을 수 없습니다."
                    ));

            // 로그인한 경우 개인 수정본 확인
            if (userId != null) {
                Personal_entry personalEntry = personalEntryRepository
                        .findByUser_IdAndEntry_Id(userId, entryId)
                        .orElse(null);

                if (personalEntry != null) {
                    return PersonalEntryDetailResponse.from(
                            entry,
                            personalEntry
                    );
                }
            }

            // 개인 수정본이 없으면 원본 반환
            return EntryDetailResponse.from(entry);
        }

        // 2. 개인 Entry 조회
        if (sourceType == EntrySourceType.PERSONAL) {

            User_entry entry = userEntryRepository.findById(entryId)
                    .orElseThrow(() -> new ApiException(
                            HttpStatus.NOT_FOUND,
                            "NOT_EXIST",
                            "해당 항목을 찾을 수 없습니다."
                    ));

            // 작성자만 조회 가능
            if (!Objects.equals(entry.getUser().getId(), userId)) {
                throw new ApiException(
                        HttpStatus.FORBIDDEN,
                        "NO_PERMISSION",
                        "해당 항목에 접근할 수 없습니다."
                );
            }

            return EntryDetailResponse.from(entry);
        }

        throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "INVALID_SOURCE_TYPE",
                "올바르지 않은 Entry 종류입니다."
        );
    }

    //==============================리스트 조회==============================
    @Transactional(readOnly = true)
    public EntryPageResponse getEntries(EntrySearchRequest request, Long userId) {
        List<EntryListResponse> entryListResponses = new ArrayList<>();

        String keyword = request.keyword();
        if (keyword != null && keyword.isBlank()) {
            keyword = null;
        }
        
        Integer page = request.page();
        String sort = request.sort();
        int size = 48;

        if (page < 0 || !Set.of("latest", "oldest", "byName").contains(sort)) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_QUERY",
                    "페이지 조건 잘못됨"
            );
        }

        Category category =
                request.categoryId() == null ? null : categoryRepository.findById(request.categoryId())
                        .orElseThrow(
                                () -> new ApiException(
                                        HttpStatus.NOT_FOUND,
                                        "CANNOT_FIND_CATEGORY",
                                        "해당 카테고리를 찾을 수 없습니다."
                                )
                        );
        SubCategory subCategory = request.subCategoryId() == null ? null : subCategoryRepository.findById(request.subCategoryId())
                .orElseThrow(
                        () -> new ApiException(
                                HttpStatus.NOT_FOUND,
                                "CANNOT_FIND_SUBCATEGORY",
                                "해당 세부 카테고리를 찾을 수 없습니다."
                        )
                );

        if (category != null && subCategory != null) {
            checkRightCategoryOfSubcategory(category, subCategory);
        }

        boolean loginCheck = userId != null;

        if(loginCheck && category != null){
            checkCategoryOwner(category,userId);
        }

        if (subCategory != null) {
            checkCategoryOwner(subCategory.getCategory(), userId);

            User owner = subCategory.getUser();

            if (owner != null &&
                    !Objects.equals(owner.getId(), userId)) {
                throw new ApiException(
                        HttpStatus.FORBIDDEN,
                        "NO_PERMISSION",
                        "해당 세부 카테고리에 접근할 수 없습니다."
                );
            }
        }

        // 내 사전은 개인 등록 항목만 페이지에 포함한다.
        boolean personalOnly = Boolean.TRUE.equals(request.personalOnly());
        if (personalOnly && !loginCheck) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "AUTH_REQUIRED", "로그인이 필요합니다.");
        }

        //카테 o 세부카테 o 키워드 o
        if (subCategory != null && keyword != null) {
            if (loginCheck) {
                List<User_entry> userEntries =
                        userEntryRepository.searchBySubCategoryAndKeywordOrderByIdDesc(subCategory.getId(), keyword, userId);

                for (User_entry entry : userEntries) {
                    entryListResponses.add(EntryListResponse.from(entry));
                }
            }

            List<Entry> entries = entryRepository.searchBySubCategoryAndKeyword(subCategory.getId(), keyword);
            for (Entry entry : entries) {
                entryListResponses.add(EntryListResponse.from(entry));
            }
        }

        //카테 o 세부카테x 키워드 o
        else if (category != null && keyword != null) {
            if (loginCheck) {
                List<User_entry> userEntries =
                        userEntryRepository.searchByCategoryAndKeywordOrderByIdDesc(category.getId(), keyword, userId);

                for (User_entry entry : userEntries) {
                    entryListResponses.add(EntryListResponse.from(entry));
                }
            }
            List<Entry> entries = entryRepository.searchByCategoryAndKeyword(category.getId(), keyword);

            for (Entry entry : entries) {
                entryListResponses.add(EntryListResponse.from(entry));
            }
        }

        //카테 o 세부카테o 키워드 x
        else if (subCategory != null) {
            if (loginCheck) {
                List<User_entry> userEntries =
                        userEntryRepository.findBySubCategoryAndUser_IdOrderByIdDesc(subCategory, userId);

                for (User_entry entry : userEntries) {
                    entryListResponses.add(EntryListResponse.from(entry));
                }
            }
            List<Entry> entries = entryRepository.findBySubCategory(subCategory);

            for (Entry entry : entries) {
                entryListResponses.add(EntryListResponse.from(entry));
            }
        }

        //카테 x 세부카테x 키워드 o
        else if (keyword != null) {
            if (loginCheck) {
                List<User_entry> userEntries =
                        userEntryRepository.searchByKeyword(keyword, userId);

                for (User_entry entry : userEntries) {
                    entryListResponses.add(EntryListResponse.from(entry));
                }
            }
            List<Entry> entries = entryRepository.findByTitleContainingIgnoreCaseOrContentContainingIgnoreCase(keyword, keyword);

            for (Entry entry : entries) {
                entryListResponses.add(EntryListResponse.from(entry));
            }
        }

        //카테 o 세부카테x 키워드 x
        else if (category != null) {
            if (loginCheck) {
                List<User_entry> userEntries =
                        userEntryRepository.findBySubCategory_Category_IdAndUser_IdOrderByIdDesc(category.getId(), userId);

                for (User_entry entry : userEntries) {
                    entryListResponses.add(EntryListResponse.from(entry));
                }
            }
            List<Entry> entries = entryRepository.findBySubCategory_Category_Id(category.getId());

            for (Entry entry : entries) {
                entryListResponses.add(EntryListResponse.from(entry));
            }
        }

        //카테 x 세부카테x 키워드 x
        else {
            if (loginCheck) {
                List<User_entry> userEntries =
                        userEntryRepository.findByUser_IdOrderByIdDesc(userId);

                for (User_entry entry : userEntries) {
                    entryListResponses.add(EntryListResponse.from(entry));
                }
            }
            List<Entry> entries = entryRepository.findAll();

            for (Entry entry : entries) {
                entryListResponses.add(EntryListResponse.from(entry));
            }
        }

        if (personalOnly) {
            entryListResponses.removeIf(entry -> entry.sourceType() == EntrySourceType.DEFAULT);
        }

        // 48개씩 나누기 전에 전체 목록을 정렬합니다.
        Comparator<EntryListResponse> order;
        if (sort.equals("byName")) {
            order = Comparator.comparing(EntryListResponse::title, String.CASE_INSENSITIVE_ORDER);
        } else {
            order = Comparator.comparing(EntryListResponse::createdAt);
        }
        // 날짜나 이름이 같아도 페이지를 넘길 때 순서가 바뀌지 않게 합니다.
        order = order.thenComparing(EntryListResponse::sourceType).thenComparing(EntryListResponse::id);
        entryListResponses.sort(sort.equals("latest") ? order.reversed() : order);

        int start = (int) Math.min((long) page * size, entryListResponses.size());
        int end = (int) Math.min((long) start + size, entryListResponses.size());

        List<EntryListResponse> content =
                new ArrayList<>(entryListResponses.subList(start, end));

        boolean hasNext = end < entryListResponses.size();

        // 한 페이지의 즐겨찾기 상태를 일괄 조회하여 카드별 추가 요청을 피한다.
        if (userId != null && !content.isEmpty()) {
            List<Long> ids = new ArrayList<>();
            for (EntryListResponse entry : content) {
                ids.add(entry.id());
            }

            // 공용과 개인 항목은 테이블이 달라 같은 ID를 가질 수 있습니다.
            Set<Long> defaults = favoriteRepository.findDefaultFavoriteIds(userId, ids);
            Set<Long> personal = favoriteRepository.findPersonalFavoriteIds(userId, ids);
            for (int i = 0; i < content.size(); i++) {
                EntryListResponse entry = content.get(i);
                boolean favorite;
                if (entry.sourceType() == EntrySourceType.DEFAULT) {
                    favorite = defaults.contains(entry.id());
                } else {
                    favorite = personal.contains(entry.id());
                }
                content.set(i, entry.withFavorite(favorite));
            }
        }
        // 48개로 자르기 전의 전체 검색 결과 수를 함께 보냅니다.
        return new EntryPageResponse(content, hasNext, entryListResponses.size());
    }

    //==============================등록==============================
    // 개인 Entry 등록
    @Transactional
    public DetailResponse createEntry(EntryRequest request, Long userId){
        User user = findUser(userId);
        Category category = findCategory(request.categoryId());
        SubCategory subCategory = findSubCategory(request.subCategoryId());

        checkRightCategoryOfSubcategory(category,subCategory);
        checkCategoryOwner(category,userId);

        //해당 세부카테고리를 등록한 유저가 아닐 시에 예외처리
        User owner = subCategory.getUser();
        if (owner != null && !Objects.equals(owner.getId(), userId)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "NO_PERMISSION",
                    "해당 세부 카테고리에 등록할 수 없습니다."
            );
        }

        User_entry newEntry = new User_entry(
                user,
                subCategory,
                request.title(),
                request.type(),
                request.description(),
                request.parameter(),
                request.returnValue(),
                request.content()
        );

        userEntryRepository.save(newEntry);

        return EntryDetailResponse.from(newEntry);
    }

    //==============================수정==============================
    // 1. 공용 Entry의 새로운 Content 수정
    @Transactional
    public DetailResponse editContent(Long entryId, Long userId, String content) {
        User user = findUser(userId);

        Entry entry = entryRepository.findById(entryId).orElseThrow(
                () -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "NOT_EXIST",
                        "해당 항목을 찾을 수 없습니다."
                )
        );

        Personal_entry personalEntry = personalEntryRepository.findByUser_IdAndEntry_Id(userId,entryId).orElse(null);
        String checkedContent = content == null ? "" : content;

        if (personalEntry != null) {
            personalEntry.setContent(checkedContent);
            personalEntryRepository.flush();

            return PersonalEntryDetailResponse.from(entry, personalEntry);
        }

        Personal_entry newPersonalEntry = new Personal_entry(user,entry,checkedContent);
        personalEntryRepository.save(newPersonalEntry);

        return PersonalEntryDetailResponse.from(entry, newPersonalEntry);
    }

    // 2. 개인 항목 수정
    @Transactional
    public DetailResponse updateEntry(Long entryId,EntryRequest request, Long userId){
        User user = findUser(userId);
        User_entry entry = findUserEntry(entryId);

        checkRightUser(entry,user);

        Category category = findCategory(request.categoryId());
        SubCategory subCategory = findSubCategory(request.subCategoryId());

        checkRightCategoryOfSubcategory(category,subCategory);
        checkCategoryOwner(category, userId);

        User subCategoryOwner = subCategory.getUser();

        if (subCategoryOwner != null &&
                !Objects.equals(subCategoryOwner.getId(), userId)) {

            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "NO_PERMISSION",
                    "해당 세부 카테고리를 사용할 수 없습니다."
            );
        }

        entry.edit(
                subCategory,
                request.title(),
                request.type(),
                request.description(),
                request.parameter(),
                request.returnValue(),
                request.content()
        );

        userEntryRepository.flush();

        return EntryDetailResponse.from(entry);
    }
    //==============================삭제==============================
    //1. 공용 항목의 개인 content 삭제시 공용 content로 반환
    @Transactional
    public DetailResponse deletePersonalContent(Long entryId, Long userId){
        User user = findUser(userId);
        Personal_entry personalEntry = personalEntryRepository
                        .findByUser_IdAndEntry_Id(userId, entryId)
                        .orElseThrow(() -> new ApiException(
                                HttpStatus.NOT_FOUND,
                                "NOT_EXIST",
                                "개인 수정 내용을 찾을 수 없습니다."
                        ));

        if(!Objects.equals(personalEntry.getUser(),user)){
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "NOT_ARROWED",
                    "해당 항목에 대한 권한이 없습니다."
            );
        }

        Entry originEntry = personalEntry.getEntry();
        personalEntryRepository.delete(personalEntry);

        return EntryDetailResponse.from(originEntry);
    }

    //2. 개인이 등록한 항목 삭제
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void deleteUserEntry(Long entryId, Long userId){
        User user = findUser(userId);

        User_entry userEntry = findUserEntry(entryId);

        checkRightUser(userEntry,user);

        SubCategory subCategory = userEntry.getSubCategory();
        boolean personalSubCategory = subCategory != null && subCategory.getUser() != null
                && Objects.equals(subCategory.getUser().getId(), userId);
        if (personalSubCategory) {
            // 같은 세부 카테고리에서 항목을 동시에 삭제해도 마지막 삭제에서 비어 있는지 확인한다.
            subCategoryRepository.findByIdForUpdate(subCategory.getId());
        }

        // 즐겨찾기와 개인 항목을 먼저 삭제한 뒤 실제로 남아 있는 공용·개인 항목을 확인한다.
        favoriteRepository.deleteByUserEntry_Id(entryId);
        userEntryRepository.delete(userEntry);
        if (personalSubCategory) {
            userEntryRepository.flush();
            Long subCategoryId = subCategory.getId();
            if (!userEntryRepository.existsBySubCategory_Id(subCategoryId)
                    && !entryRepository.existsBySubCategory_Id(subCategoryId)) {
                subCategoryRepository.delete(subCategory);
            }
        }
    }

    //==============================공용==============================
    //User 확인
    private User findUser(Long userId){
        if (userId == null) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "AUTH_REQUIRED",
                    "로그인 후 이용 가능합니다."
            );
        }

        User user = userRepository.findById(userId).orElseThrow(
                () -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CANNOT_FIND_USER_INFO",
                        "유저 정보를 찾을 수 없습니다."
                )
        );

        return user;
    }
    //UserEntry 찾기
    private User_entry findUserEntry(Long entryId){
        User_entry entry = userEntryRepository.findById(entryId).orElseThrow(
                () -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "NOT_EXIST",
                        "해당 항목을 찾을 수 없습니다."
                )
        );
        return entry;
    }
    //UserEntry의 맞는 소유주인지 확인
    private void checkRightUser(User_entry entry, User user){
        if(!Objects.equals(entry.getUser(),user)){
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "NOT_ARROWED",
                    "해당 항목에 대한 권한이 없습니다."
            );
        }
    }

    //카테고리 찾기
    private Category findCategory(Long categoryId){
        Category category = categoryRepository.findById(categoryId).orElseThrow(
                ()-> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CANNOT_FIND_CATEGORY",
                        "해당 카테고리를 찾을 수 없습니다."
                )
        );

        return category;
    }

    //세부카테고리 찾기
    private SubCategory findSubCategory(Long subCategoryId){
        SubCategory subCategory = subCategoryRepository.findById(subCategoryId).orElseThrow(
                ()-> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CANNOT_FIND_CATEGORY",
                        "해당 세부 카테고리를 찾을 수 없습니다."
                )
        );
        return subCategory;
    }

    //해당 카테고리에 종속된 세부카테고리가 아닐 시 예외처리
    private void checkRightCategoryOfSubcategory(Category category, SubCategory subCategory){
        if (!Objects.equals(
                category.getId(),
                subCategory.getCategory().getId()
        )) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_CATEGORY",
                    "카테고리와 세부 카테고리가 일치하지 않습니다."
            );
        }
    }

    // 카테고리 소유자 확인
    private void checkCategoryOwner(Category category, Long userId) {
        User owner = category.getUser();

        if (owner != null &&
                !Objects.equals(owner.getId(), userId)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "NO_PERMISSION",
                    "해당 카테고리에 접근할 수 없습니다."
            );
        }
    }
}
