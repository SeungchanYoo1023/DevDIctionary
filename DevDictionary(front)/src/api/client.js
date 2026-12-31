// Vite가 /api로 시작하는 요청을 Spring 서버로 전달합니다.
export const BASE_URL = '/api';

// 실패했을 때만 Spring의 오류 메시지를 읽습니다.
// 로그인·회원가입 중에는 401이 발생해도 세션 만료로 처리하지 않습니다.
export async function getErrorMessage(res, checkSession = true) {
    if (checkSession && res.status === 401) {
        window.dispatchEvent(new Event('session-expired'));
    }

    const fallback = '서버에 요청을 처리하지 못했습니다.';
    try {
        const data = await res.json();
        if (data.fieldErrors) {
            const message = Object.values(data.fieldErrors).join(' ');
            if (message) return message;
        }
        return data.message || fallback;
    } catch {
        return fallback;
    }
}
