package com.personal.devDictionary.service;

import com.personal.devDictionary.dto.LoginRequest;
import com.personal.devDictionary.dto.SignUpRequest;
import com.personal.devDictionary.dto.UserResponse;
import com.personal.devDictionary.entity.Users;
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

        Users user = new Users(name, email, passwordHash, null);

        userRepository.save(user);

        return UserResponse.from(user);
    }

    //로그인
    @Transactional(readOnly = true)
    public Users login(LoginRequest request){
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        Users user = userRepository.findByEmail(email).orElse(null);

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

    //회원 조회
    @Transactional(readOnly = true)
    public Users require(Long id){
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
