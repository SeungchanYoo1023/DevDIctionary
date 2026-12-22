package com.personal.devDictionary.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

@Component
public class LoginCheckFilter extends OncePerRequestFilter {
    // OncePerRequestFilter: 추상 클래스. HTTP 요청을 검사하는 Filter 구현에 사용.

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, // 요청 경로, 세션 정보를 읽을 HTTP 요청.
            HttpServletResponse response, // 비로그인 시 리다이렉트나 401 JSON 을 보낼 HTTP 응답
            FilterChain filterChain // 로그인 검사를 통과한 요청을 다음 필터로 전달할 객체
    ) throws ServletException, IOException {
        // 1. 경로 뽑기
        String path = request.getRequestURI().substring(request.getContextPath().length());

        // 로그인 후에만 접근 가능한 HTML 화면 구분하기
        boolean page = Set.of("/???").contains(path);

        // 게시글, 댓글 API 에도 접근 제한 적용
        boolean api = path.startsWith("/???");

        // 로그인 여부 판별
        HttpSession session = request.getSession(false); // 로그인 기록 찾기
        boolean loggedIn = session != null && session.getAttribute("LOGIN_USER_ID") != null;

        // 보호 대상이면서 비로그인 상태면 차단
        if ((page || api) && !loggedIn) {
            if (page) {
                response.sendRedirect(request.getContextPath() + "/???");
                return;
            }

            // API 요청은 401 JSON 으로 응답
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(
                    "{\"code\":\"AUTH_REQUIRED\", \"message\":\"로그인이 필요합니다.\", \"fieldError\":{}}");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
