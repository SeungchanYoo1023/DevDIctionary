import { BASE_URL, getErrorMessage } from './client';

// 현재 로그인한 사용자 조회
export async function getSession(signal) {
    const res = await fetch(BASE_URL + '/me', {
        signal,
        credentials: 'include',
        cache: 'no-store',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res));
    }
    return res.json();
}

// 이메일과 비밀번호를 JSON으로 전송합니다.
export async function signIn(body) {
    const res = await fetch(BASE_URL + '/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body),
        credentials: 'include',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res, false));
    }
    return res.json();
}

// 회원가입
export async function signUp(body) {
    const res = await fetch(BASE_URL + '/signup', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body),
        credentials: 'include',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res, false));
    }
    return res.json();
}

// 로그아웃은 응답 본문이 없으므로 res.json()을 호출하지 않습니다.
export async function signOut() {
    const res = await fetch(BASE_URL + '/logout', {
        method: 'POST',
        credentials: 'include',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res));
    }
}

// Google 로그인은 브라우저가 직접 이 주소로 이동합니다.
export const googleLoginUrl = BASE_URL + '/auth/google';
