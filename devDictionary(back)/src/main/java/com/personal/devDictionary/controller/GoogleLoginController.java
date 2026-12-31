package com.personal.devDictionary.controller;

import com.personal.devDictionary.exception.ApiException;
import com.personal.devDictionary.entity.User;
import com.personal.devDictionary.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

@RestController
@RequestMapping("/api/auth/google")
public class GoogleLoginController {
    private static final String ATTEMPT = "GOOGLE_LOGIN_ATTEMPT";
    private final SecureRandom random = new SecureRandom();
    private final UserService users;
    private final RestClient google;
    private final String clientId;
    private final String clientSecret;
    private final String callback;

    public GoogleLoginController(
            UserService users,
            @Value("${app.google.client-id:}") String clientId,
            @Value("${app.google.client-secret:}") String clientSecret,
            @Value("${app.google.redirect-uri:http://localhost:3000/api/auth/google/callback}") String callback
    ) {
        this.users = users;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.callback = callback;
        // Google 서버가 응답하지 않으면 연결과 응답을 각각 최대 5초만 기다립니다.
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(5000);
        this.google = RestClient.builder().requestFactory(factory).build();
    }

    // 1. React에서 Google 로그인 버튼을 누르면 이 주소로 들어옵니다.
    @GetMapping
    public ResponseEntity<Void> start(HttpServletRequest request) {
        if (clientId.isBlank() || clientSecret.isBlank()) {
            return redirect("/login?google=unconfigured");
        }

        // state는 요청을 현재 세션에 묶고, PKCE 검증값은 브라우저에 노출하지 않는다.
        String state = randomValue();
        String verifier = randomValue();
        // 인증 요청은 5분 동안만 유효합니다. 브라우저에는 verifier의 해시만 보냅니다.
        Attempt attempt = new Attempt(state, verifier, Instant.now().plusSeconds(300));
        request.getSession().setAttribute(ATTEMPT, attempt);
        URI authorization = UriComponentsBuilder.fromUriString("https://accounts.google.com/o/oauth2/v2/auth")
                .queryParam("client_id", "{client}")
                .queryParam("redirect_uri", "{callback}")
                .queryParam("response_type", "code")
                .queryParam("scope", "{scope}")
                .queryParam("state", state)
                .queryParam("code_challenge", challenge(verifier))
                .queryParam("code_challenge_method", "S256")
                .encode().buildAndExpand(clientId, callback, "openid email profile").toUri();
        return redirect(authorization.toASCIIString());
    }

    // 2. Google이 보내 준 state와 로그인 시작 때 저장한 값을 비교합니다.
    @GetMapping("/callback")
    public ResponseEntity<Void> callback(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String state,
            HttpServletRequest request
    ) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return redirect("/login?google=failed");
        }
        Attempt attempt = (Attempt) session.getAttribute(ATTEMPT);
        if (attempt == null || !attempt.state().equals(state) || Instant.now().isAfter(attempt.expires())) {
            return redirect("/login?google=failed");
        }

        // 같은 요청을 두 번 사용하지 않도록 처리한 로그인 정보를 지웁니다.
        session.removeAttribute(ATTEMPT);
        if (code == null) {
            return redirect("/login?google=failed");
        }

        try {
            // 3. 승인 코드로 토큰을 받고 그 토큰으로 Google 사용자 정보를 요청합니다.
            TokenResponse token = requestToken(code, attempt.verifier());
            if (token == null || token.access_token() == null || token.access_token().isBlank()) {
                return redirect("/login?google=failed");
            }

            GoogleProfile profile = requestProfile(token.access_token());
            if (profile == null || !profile.email_verified() || !validField(profile.sub()) || !validField(profile.email())) {
                return redirect("/login?google=failed");
            }

            // 4. Google 계정 번호(sub)로 회원을 찾고 이메일 로그인과 같은 세션을 만듭니다.
            String name = profile.name();
            if (name == null || name.isBlank()) {
                name = profile.email();
            }
            User user = users.loginWithGoogle(profile.sub(), profile.email(), name);
            UserController.startSession(request, user);
            return redirect("/");
        } catch (ApiException ex) {
            return redirect("/login?google=duplicate");
        } catch (RestClientException | DataIntegrityViolationException ex) {
            return redirect("/login?google=failed");
        }
    }

    // Google의 JSON 응답 중 로그인에 필요한 필드만 같은 이름으로 받습니다.
    private record TokenResponse(String access_token) {}
    private record GoogleProfile(String sub, String email, boolean email_verified, String name) {}

    private TokenResponse requestToken(String code, String verifier) {
        // client_secret은 Spring 서버에서 Google로 직접 전달합니다.
        LinkedMultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.set("grant_type", "authorization_code");
        form.set("code", code);
        form.set("code_verifier", verifier);
        form.set("client_id", clientId);
        form.set("client_secret", clientSecret);
        form.set("redirect_uri", callback);
        return google.post().uri("https://oauth2.googleapis.com/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form).retrieve().body(TokenResponse.class);
    }

    private GoogleProfile requestProfile(String accessToken) {
        return google.get().uri("https://openidconnect.googleapis.com/v1/userinfo")
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve().body(GoogleProfile.class);
    }

    // 회원 테이블의 이메일과 Google 계정 번호 길이에 맞는지 검사합니다.
    private boolean validField(String value) {
        return value != null && !value.isBlank() && value.length() <= 255;
    }

    // 매 로그인마다 추측하기 어려운 새 state와 verifier를 만듭니다.
    private String randomValue() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    // Google이 승인 코드와 함께 받은 verifier를 확인할 수 있도록 PKCE 규격에 맞춰 변환합니다.
    private String challenge(String verifier) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(StandardCharsets.US_ASCII));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    // 로그인 결과를 브라우저에 저장하지 않고 지정한 화면으로 이동합니다.
    private ResponseEntity<Void> redirect(String location) {
        return ResponseEntity.status(HttpStatus.SEE_OTHER).location(URI.create(location))
                .header("Cache-Control", "no-store").header("Referrer-Policy", "no-referrer").build();
    }

    private record Attempt(String state, String verifier, Instant expires) {}
}
