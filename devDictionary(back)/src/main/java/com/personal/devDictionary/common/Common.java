package com.personal.devDictionary.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import com.personal.devDictionary.exception.ApiException;
import org.springframework.http.HttpStatus;

public class Common {
    // 공용 목록은 비로그인 사용자도 볼 수 있으므로 세션이 없으면 null을 반환합니다.
    public static Long getLoginUserId(HttpServletRequest request){
        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }
        return (Long) session.getAttribute("LOGIN_USER_ID");
    }

    // 삭제 요청은 로그인한 사용자의 세션 ID로만 소유자를 확인합니다.
    public static Long requireLoginUserId(HttpServletRequest request) {
        Long userId = getLoginUserId(request);
        if (userId == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "AUTH_REQUIRED", "로그인이 만료되었습니다. 다시 로그인해 주세요.");
        }
        return userId;
    }
}
