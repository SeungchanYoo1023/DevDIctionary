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

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getRequestURI()
                .substring(request.getContextPath().length());

        // 즐겨찾기 API 외에는 필터 건너뛰기
        return !(path.equals("/api/favorite")
                || path.startsWith("/api/favorite/"));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        boolean loggedIn =
                session != null
                        && session.getAttribute("LOGIN_USER_ID") != null;

        if (!loggedIn) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");

            response.getWriter().write("""
                    {
                        "code": "AUTH_REQUIRED",
                        "message": "로그인이 필요합니다.",
                        "fieldError": {}
                    }
                    """);

            return;
        }

        filterChain.doFilter(request, response);
    }
}
