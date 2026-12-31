import { useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router';
import { googleLoginUrl, signIn, signUp } from '../api/auth';

const emailKey = 'devDictionary.rememberedEmail';

function readEmail() {
    try {
        return localStorage.getItem(emailKey) ?? '';
    } catch {
        return '';
    }
}

// 브라우저가 저장소 접근을 차단해도 로그인은 계속 진행합니다.
function rememberEmail(email) {
    try {
        if (email) localStorage.setItem(emailKey, email);
        else localStorage.removeItem(emailKey);
    } catch {
        // 저장이 제한된 환경에서는 이메일 유지를 건너뜁니다.
    }
}

const googleErrors = {
    unconfigured: '서버에서 Google 로그인 설정이 필요합니다.',
    duplicate: '이미 등록된 이메일입니다. 기존 로그인 방식을 사용해 주세요.',
    failed: 'Google 로그인을 완료하지 못했습니다. 다시 시도해 주세요.',
};

export default function AuthPage({ signup = false, onLogin }) {
    const [params] = useSearchParams();
    const navigate = useNavigate();
    const [pending, setPending] = useState(false);
    const [savedEmail] = useState(() => signup ? '' : readEmail());
    const [remember, setRemember] = useState(Boolean(savedEmail));
    const [error, setError] = useState('');
    const message = error || googleErrors[params.get('google')];

    async function submit(event) {
        event.preventDefault();
        setPending(true);
        setError('');
        const body = Object.fromEntries(new FormData(event.currentTarget));
        try {
            const user = await (signup ? signUp : signIn)(body);
            if (signup) navigate('/login?registered=1', { replace: true });
            else {
                // 로그인에 성공한 이메일만 저장하고 비밀번호는 저장하지 않습니다.
                rememberEmail(remember ? body.email.trim() : '');
                onLogin(user);
                navigate('/', { replace: true });
            }
        } catch (error) {
            setError(error.message);
        } finally {
            setPending(false);
        }
    }

    return (
        <section className="auth_card">
            <h1>{signup ? '회원가입' : '로그인'}</h1>
            {!signup && params.has('expired') && <p role="status">로그인이 만료되었습니다. 다시 로그인해 주세요.</p>}
            {!signup && params.has('registered') && <p role="status">가입이 완료되었습니다. 로그인해 주세요.</p>}
            <form className="addVocab_form" onSubmit={submit}>
                {signup && <label className="form_field"><span>이름</span>
                    <input name="name" autoComplete="name" required maxLength={50} /></label>}
                <label className="form_field"><span>이메일</span>
                    <input type="email" name="email" defaultValue={savedEmail} autoComplete="username" required maxLength={200} /></label>
                <label className="form_field"><span>비밀번호</span>
                    <input type="password" name="password" autoComplete={signup ? 'new-password' : 'current-password'}
                        minLength={signup ? 8 : undefined} maxLength={50} required />
                    {signup && <small>영문 대소문자, 숫자, 특수문자를 포함한 8~50자</small>}
                </label>
                {!signup && <label className="remember_email">
                    <input type="checkbox" checked={remember} disabled={pending} onChange={event => {
                        setRemember(event.target.checked);
                        if (!event.target.checked) rememberEmail('');
                    }} />
                    이메일 유지하기
                </label>}
                {message && <p className="form_error" role="alert">{message}</p>}
                <button className="primary_button" disabled={pending}>{signup ? '가입하기' : '로그인'}</button>
            </form>
            {!signup && <a className="google_button" href={googleLoginUrl}>
                <span className="google_mark">G</span>Google로 로그인
            </a>}
            <Link className="auth_switch" to={signup ? '/login' : '/signup'}>
                {signup ? '로그인하러 가기' : '회원가입하러 가기'} <span aria-hidden="true">→</span>
            </Link>
        </section>
    );
}
