package com.personal.devDictionary.service;

import com.personal.devDictionary.common.EntrySourceType;
import com.personal.devDictionary.dto.EntryListResponse;
import com.personal.devDictionary.dto.EntryPageResponse;
import com.personal.devDictionary.entity.Entry;
import com.personal.devDictionary.entity.Favorite;
import com.personal.devDictionary.entity.User;
import com.personal.devDictionary.entity.User_entry;
import com.personal.devDictionary.exception.ApiException;
import com.personal.devDictionary.repository.EntryRepository;
import com.personal.devDictionary.repository.FavoriteRepository;
import com.personal.devDictionary.repository.UserEntryRepository;
import com.personal.devDictionary.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.JpaSort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FavoriteService {
    private final FavoriteRepository favoriteRepository;
    private final EntryRepository entryRepository;
    private final UserEntryRepository userEntryRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<Long> getFavoriteSubcategoryIds(Long userId) {
        if (userId == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "LOGIN_REQUIRE", "로그인 후 이용 가능합니다.");
        }
        return favoriteRepository.findFavoriteSubcategoryIds(userId);
    }

    // 조회
    @Transactional(readOnly = true)
    public EntryPageResponse getFavorites(Long subCategoryId, Long userId, int page, String sort, String keyword){
        if(userId == null){
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "LOGIN_REQUIRE",
                    "로그인 후 이용 가능합니다."
            );
        }


        if(sort == null || !Set.of("byName","latest","oldest").contains(sort)){
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "BAD_REQUEST",
                    "잘못된 요청입니다."
            );
        }

        Sort sorting;

        if (sort.equals("byName")) {
            sorting = JpaSort.unsafe(
                    Sort.Direction.ASC,
                    "LOWER(COALESCE(e.title, ue.title))"
            ).and(Sort.by("id").ascending());

        } else if (sort.equals("oldest")) {
            sorting = Sort.by("createdAt").ascending().and(Sort.by("id").ascending());
        } else {
            sorting = Sort.by("createdAt").descending().and(Sort.by("id").descending());
        }

        PageRequest pageable = PageRequest.of(page, 48, sorting);

        // 검색과 세부 카테고리 필터를 먼저 적용한 뒤 48개씩 조회한다.
        String term = keyword == null || keyword.isBlank() ? null : keyword.trim();
        Page<Favorite> favorites = favoriteRepository.searchFavorites(userId, subCategoryId, term, pageable);

        List<EntryListResponse> entryList = new ArrayList<>();

        for(Favorite favorite: favorites){
            if(favorite.getEntry() != null){
                entryList.add(EntryListResponse.from(favorite.getEntry()).withFavorite(true));
            } else if (favorite.getUserEntry() != null) {
                entryList.add(EntryListResponse.from(favorite.getUserEntry()).withFavorite(true));
            } else {
                throw new ApiException(
                        HttpStatus.CONFLICT,
                        "DATA_COLLECT_ERROR",
                        "데이터 불러오기 실패"
                );
            }
        }

        return new EntryPageResponse(entryList, favorites.hasNext(), favorites.getTotalElements());
    }

    //등록
    @Transactional
    public void addFavorite(Long entryId, EntrySourceType entrySourceType, Long userId){
        Favorite favorite = null;
        User user = findUser(userId);

        if(entryId == null || entrySourceType == null){
            throw new ApiException(HttpStatus.BAD_REQUEST,"BAD_REQUEST","항목 찾기 실패");
        }

        if(entrySourceType == EntrySourceType.DEFAULT){
            if(favoriteRepository.existsByEntry_IdAndUser_Id(entryId,userId)){
               throw new ApiException(
                       HttpStatus.CONFLICT,
                       "ALREADY_REGISTERED",
                       "이미 즐겨찾기 등록된 항목입니다."
               );
            }
            favorite = new Favorite(user,findEntry(entryId));
        } else if (entrySourceType == EntrySourceType.PERSONAL) {
            if(favoriteRepository.existsByUserEntry_IdAndUser_Id(entryId,userId)){
                throw new ApiException(
                        HttpStatus.CONFLICT,
                        "ALREADY_REGISTERED",
                        "이미 즐겨찾기 등록된 항목입니다."
                );
            }
            User_entry userEntry = findUserEntry(entryId);
            checkRightUser(userEntry,user);

            favorite = new Favorite(user, userEntry);
        }

        if(favorite == null){
            throw new ApiException(HttpStatus.CONFLICT,"DATA_TRENSFER_FAILED","데이터 전송 실패");
        }
        favoriteRepository.save(favorite);
    }

    //삭제
    @Transactional
    public void deleteFavorite(Long entryId, EntrySourceType entrySourceType, Long userId) {
        User user = findUser(userId);

        if (entryId == null || entrySourceType == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "BAD_REQUEST",
                    "잘못된 요청입니다."
            );
        }

        Favorite favorite;

        if (entrySourceType == EntrySourceType.DEFAULT) {
            favorite = favoriteRepository
                    .findByEntry_IdAndUser_Id(entryId, userId);

        } else if (entrySourceType == EntrySourceType.PERSONAL) {
            favorite = favoriteRepository
                    .findByUserEntry_IdAndUser_Id(entryId, userId);

        } else {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_SOURCE_TYPE",
                    "잘못된 항목 종류입니다."
            );
        }

        if (favorite == null) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "NOT_EXIST",
                    "등록된 즐겨찾기가 없습니다."
            );
        }

        favoriteRepository.delete(favorite);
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

    //Entry 찾기
    private Entry findEntry(Long entryId){
        Entry entry = entryRepository.findById(entryId).orElseThrow(
                () -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "NOT_EXIST",
                        "해당 항목을 찾을 수 없습니다."
                )
        );
        return entry;
    }
}
