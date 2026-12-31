package com.personal.devDictionary.controller;

import com.personal.devDictionary.dto.LoginRequest;
import com.personal.devDictionary.common.Common;
import com.personal.devDictionary.dto.SignUpRequest;
import com.personal.devDictionary.dto.UserResponse;
import com.personal.devDictionary.entity.User;
import com.personal.devDictionary.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    //로그인
    @PostMapping("/login")
    public UserResponse logIn(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ){

        User user = userService.login(request);

        startSession(httpRequest, user);


        return UserResponse.from(user);
    }

    // 두 로그인 방식이 같은 세션을 사용하며 로그인 직후 세션 ID를 교체한다.
    static void startSession(HttpServletRequest request, User user) {
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute("LOGIN_USER_ID", user.getId());
    }

    //로그아웃
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logOut(HttpServletRequest request){
        HttpSession session = request.getSession(false);

        if(session != null){
            session.invalidate();
        }
    }

    //로그인 상태조회
    @GetMapping("/me")
    public Map<String, Object> me(HttpServletRequest request){
        // 삭제 요청과 동일한 기준으로 현재 로그인 상태를 확인합니다.
        Long id = Common.getLoginUserId(request);

        Map<String, Object> map = new HashMap<>();
        map.put("authenticated", id != null);
        map.put("user", id == null ? null : UserResponse.from(userService.require(id)));

        return map;
    }
    //회원가입
    @PostMapping("/signup")
    public UserResponse signUp(@Valid @RequestBody SignUpRequest request){
        return userService.signUp(request);
    }
}
