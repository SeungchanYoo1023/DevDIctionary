import { Link } from 'react-router';
import '../css/Main.css';

export default function Main({ title, user, loading, onAdd, onLogout, children }) {
    return (
        <main className="main_content">
            <div className="top_box">
                <div className="top_left">
                    <span>REFERENCE</span><span className="breadcrumb_slash">/</span><strong>{title}</strong>
                </div>
                <div className="top_right">
                    {user ? <>
                        <span className="user_greeting">{user.name}님 환영합니다</span>
                        <button className="secondary_button" onClick={onLogout}>로그아웃</button>
                        {onAdd && <button className="primary_button" onClick={onAdd}>＋ 내 항목 추가</button>}
                    </> : !loading && <nav className="auth_links" aria-label="계정">
                        <Link className="secondary_button" to="/login">로그인</Link>
                        <Link className="primary_button" to="/signup">회원가입</Link>
                    </nav>}
                </div>
            </div>
            <div className="main_inner">{children}</div>
        </main>
    );
}
