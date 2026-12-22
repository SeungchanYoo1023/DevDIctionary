import { useContext } from 'react';

import { categoryContext } from '../context/CategoryProvider';
import '../css/H&F.css';
import devDictionaryLogo from '/devdictionary-logo.png';
import { Link } from 'react-router';

function Header() {
    const { category, changeCategory } = useContext(categoryContext);

    const languages = [
        'HTML',
        'CSS',
        'JavaScript',
        'React',
        'Java',
        'Spring',
        'MySQL'
    ];

    const libraries = [
        { name: '전체 라이브러리', icon: '▦' },
        { name: '즐겨찾기', icon: '☆' },
        { name: '내 사전', icon: '▤' }
    ];

    return (
        <header className="sidebar">
            <div className="logo_box">
                <Link to={"/"}>
                    <img
                        className="logo_image"
                        src={devDictionaryLogo}
                        alt="DevDictionary 로고"
                    />

                    <div className="logo_text">
                        <strong>DevDictionary</strong>
                        <span>Developer Reference</span>
                    </div>
                </Link>
            </div>

            <nav className="sidebar_nav" aria-label="사전 메뉴">
                <p className="sidebar_group_title">라이브러리</p>

                <ul className="sidebar_list">
                    {libraries.map((item) => (
                        <li key={item.name}>
                            <button
                                type="button"
                                value={item.name}
                                onClick={changeCategory}
                                className={
                                    category === item.name
                                        ? 'sidebar_button selected'
                                        : 'sidebar_button'
                                }
                            >
                                <span className="sidebar_icon" aria-hidden="true">
                                    {item.icon}
                                </span>
                                {item.name}
                            </button>
                        </li>
                    ))}
                </ul>

                <p className="sidebar_group_title language_title">
                    기술 스택
                </p>

                <ul className="sidebar_list">
                    {languages.map((language) => (
                        <li key={language}>
                            <button
                                type="button"
                                value={language}
                                onClick={changeCategory}
                                className={
                                    category === language
                                        ? 'sidebar_button selected'
                                        : 'sidebar_button'
                                }
                            >
                                <span className="language_dot" aria-hidden="true" />
                                {language}
                            </button>
                        </li>
                    ))}
                </ul>
            </nav>

            <div className="sidebar_bottom">
                <span className="sidebar_bottom_icon" aria-hidden="true">✦</span>
                <div>
                    <strong>나만의 코딩 사전</strong>
                    <p>필요한 개념을 한곳에 모으세요.</p>
                </div>
            </div>
        </header>
    );
}

export default Header;
