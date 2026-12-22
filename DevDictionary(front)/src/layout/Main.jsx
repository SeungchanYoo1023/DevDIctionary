import { useContext } from 'react';

import Banner from '../components/Banner';
import Search from '../components/Search';

import { categoryContext } from '../context/CategoryProvider';
import { vocabAddContext } from '../context/VocabAddProvider';

import '../css/Main.css';

function Main({ children }) {
    const { category } = useContext(categoryContext);
    const { vocabAddActive } = useContext(vocabAddContext);

    return (
        <main className="main_content">
            <div className="top_box">
                <div className="top_left">
                    <span>REFERENCE</span>
                    <span className="breadcrumb_slash">/</span>
                    <strong>{category}</strong>
                </div>

                <div className="top_right">
                    {/* Google OAuth 연결은 직접 추가하세요. */}
                    <button className="google_button" type="button">
                        <span className="google_mark" aria-hidden="true">G</span>
                        Google로 로그인
                    </button>

                    <button
                        className="primary_button"
                        type="button"
                        onClick={vocabAddActive}
                    >
                        <span aria-hidden="true">＋</span>
                        항목 추가
                    </button>
                </div>
            </div>

            <div className="main_inner">
                <Banner />
                <Search />
                {children}
            </div>
        </main>
    );
}

export default Main;
