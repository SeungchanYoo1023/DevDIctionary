package com.personal.devDictionary.service;

import com.personal.devDictionary.dto.LoginRequest;
import com.personal.devDictionary.dto.SignUpRequest;
import com.personal.devDictionary.dto.UserResponse;
import com.personal.devDictionary.entity.User;
import com.personal.devDictionary.exception.ApiException;
import com.personal.devDictionary.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    //회원가입
    @Transactional
    public UserResponse signUp(SignUpRequest request){
        String name = request.name().trim();

        //이름 공백 확인
        if(name.isEmpty()){
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "VALIDATION_ERROR",
                    "이름을 입력해주시오"
            );
        }

        String email = request.email().trim().toLowerCase(Locale.ROOT);

        //등록된 이메일인지 확인
        if(userRepository.existsByEmail(email)){
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "DUPLCATE_EMAIL",
                    "이미 사용중인 이메일 입니다."
            );
        }

        String passwordHash = encoder.encode(request.password());

        User user = new User(name, email, passwordHash, null);

        userRepository.save(user);

        return UserResponse.from(user);
    }

    //로그인
    @Transactional(readOnly = true)
    public User login(LoginRequest request){
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email).orElse(null);

        if(
            user == null ||
            user.getPasswordHash() == null ||
            !encoder.matches(request.password(),user.getPasswordHash())
        ){
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "LOGIN_FAILED",
                    "일치하는 회원 정보가 없습니다."
            );
        }

        return user;
    }

    // Google의 고유 식별자로 계정을 찾는다. 기존 이메일 계정은 자동 연결하지 않는다.
    @Transactional
    public User loginWithGoogle(String subject, String email, String name) {
        User existingUser = userRepository.findByGoogleSub(subject).orElse(null);
        if (existingUser != null) {
            return existingUser;
        }

        // 첫 Google 로그인인 경우 이미 이메일로 가입한 계정이 있는지 검사합니다.
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(normalized)) {
            throw new ApiException(HttpStatus.CONFLICT, "GOOGLE_EMAIL_IN_USE", "이미 등록된 이메일입니다.");
        }

        // users.name은 최대 100자입니다. 이모지처럼 두 칸을 쓰는 문자도 한 글자로 셉니다.
        if (name.codePointCount(0, name.length()) > 100) {
            name = name.substring(0, name.offsetByCodePoints(0, 100));
        }
        User newUser = new User(name, normalized, null, subject);
        return userRepository.save(newUser);
    }

    //회원 조회
    @Transactional(readOnly = true)
    public User require(Long id){
        return userRepository.findById(id)
                .orElseThrow(
                        () -> new ApiException(
                                HttpStatus.UNAUTHORIZED,
                                "AUTH_REQUIRED",
                                "로그인이 필요합니다."
                        )
        );
    }
}
