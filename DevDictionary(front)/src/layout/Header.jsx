import { useEffect, useRef, useState } from 'react';
import { createCategory } from '../api/categories';
import { NavLink } from 'react-router';
import '../css/H&F.css';

const libraries = [
    { path: '/', name: '전체 라이브러리', icon: '▦' },
    { path: '/favorites', name: '즐겨찾기', icon: '☆' },
    { path: '/mine', name: '내 사전', icon: '▤' },
];
const navStyle = ({ isActive }) => 'sidebar_button' + (isActive ? ' selected' : '');

export default function Header({ categories, loggedIn, onCategoryAdded, onCategoryAction }) {
    const [showAdd, setShowAdd] = useState(false);
    const activePanel = useRef(null);

    // 추가 입력창은 바깥 클릭이나 Escape로 닫습니다.
    useEffect(() => {
        if (!showAdd) return;
        function closeOutside(event) {
            if (!activePanel.current?.contains(event.target)) setShowAdd(false);
        }
        function closeOnEscape(event) {
            if (event.key === 'Escape') setShowAdd(false);
        }
        document.addEventListener('pointerdown', closeOutside);
        document.addEventListener('keydown', closeOnEscape);
        return () => {
            document.removeEventListener('pointerdown', closeOutside);
            document.removeEventListener('keydown', closeOnEscape);
        };
    }, [showAdd]);

    return (
        <aside className="sidebar">
            <div className="logo_box">
                <NavLink to="/">
                    <img className="logo_image" src="/devdictionary-logo.png" alt="" />
                    <div className="logo_text"><strong>DevDictionary</strong><span>Developer Reference</span></div>
                </NavLink>
            </div>
            <nav className="sidebar_nav" aria-label="사전 메뉴">
                <p className="sidebar_group_title">라이브러리</p>
                <ul className="sidebar_list">
                    {libraries.map(({ path, name, icon }) => (
                        <li key={path}><NavLink to={path} end className={navStyle}>
                            <span className="sidebar_icon" aria-hidden="true">{icon}</span>{name}
                        </NavLink></li>
                    ))}
                </ul>
                <div ref={showAdd ? activePanel : null}>
                    <div className="sidebar_stack_heading">
                        <p className="sidebar_group_title">기술 스택</p>
                        {loggedIn && <button className="sidebar_icon_button stack_toggle" type="button"
                            aria-label={showAdd ? '기술 스택 추가 닫기' : '기술 스택 추가'} aria-expanded={showAdd}
                            onClick={() => setShowAdd(!showAdd)}>{showAdd ? null : '+'}</button>}
                    </div>
                    {loggedIn && showAdd && <CategoryForm onSaved={() => {
                        onCategoryAdded();
                        setShowAdd(false);
                    }} />}
                </div>
                <ul className="sidebar_list">
                    {categories.map(category => (
                        <li key={category.id} className="sidebar_category">
                            <NavLink to={'/library/' + category.id} className={navStyle}>
                                <span className="language_dot" aria-hidden="true" />{category.categoryName}
                            </NavLink>
                            {loggedIn && <button className="sidebar_icon_button category_options_button"
                                type="button" aria-label={category.categoryName + ' 옵션'} aria-haspopup="dialog"
                                onClick={() => onCategoryAction(category)}>⋯</button>}
                        </li>
                    ))}
                </ul>
            </nav>
        </aside>
    );
}

function CategoryForm({ onSaved }) {
    const [name, setName] = useState('');
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState('');

    async function submit(event) {
        event.preventDefault();
        if (busy) return;
        if (!name.trim()) {
            setError('카테고리 이름을 입력해 주세요.');
            return;
        }

        setBusy(true);
        setError('');
        try {
            await createCategory(name.trim());
            onSaved();
        } catch (error) {
            setError(error.message);
        } finally {
            setBusy(false);
        }
    }

    return <form className="sidebar_category_form" onSubmit={submit}>
        {/* 입력란 하나로 구성된 폼은 Enter를 누르면 submit 이벤트가 발생합니다. */}
        <input autoFocus name="name" value={name} onChange={event => setName(event.target.value)}
            aria-label="새 기술 스택 이름" placeholder="이름 입력 후 Enter" enterKeyHint="done"
            required maxLength={20} readOnly={busy} />
        {error && <p className="form_error" role="alert">{error}</p>}
    </form>;
}
