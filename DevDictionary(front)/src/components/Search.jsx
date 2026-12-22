import { useContext } from 'react';

import { categoryContext } from '../context/CategoryProvider';

function Search() {
    const { category } = useContext(categoryContext);

    const languages = [
        'HTML',
        'CSS',
        'JavaScript',
        'React',
        'Java',
        'Spring',
        'MySQL'
    ];

    // 화면 디자인 확인용 예시 카드입니다.
    // 실제 리스트는 나중에 API로 가져온 데이터로 교체하세요.
    const previewEntries = [
        {
            id: 1,
            language: 'Java',
            type: '메서드',
            title: 'String.substring()',
            category: 'String',
            description: '문자열에서 원하는 범위의 문자를 추출합니다.',
            returnValue: 'String'
        },
        {
            id: 2,
            language: 'JavaScript',
            type: '메서드',
            title: 'Array.includes()',
            category: 'Array',
            description: '배열 안에 특정 값이 포함되어 있는지 확인합니다.',
            returnValue: 'boolean'
        },
        {
            id: 3,
            language: 'Spring',
            type: '메서드',
            title: 'ResponseEntity.ok()',
            category: 'ResponseEntity',
            description: 'HTTP 200 OK 응답을 생성합니다.',
            returnValue: 'ResponseEntity<T>'
        },
        {
            id: 4,
            language: 'React',
            type: 'Hook',
            title: 'useState()',
            category: 'Hooks',
            description: '컴포넌트 안에서 상태를 관리합니다.',
            returnValue: '[state, setState]'
        },
        {
            id: 5,
            language: 'CSS',
            type: '속성',
            title: 'display: flex',
            category: 'Layout',
            description: '자식 요소들을 유연한 레이아웃으로 배치합니다.',
            returnValue: '레이아웃 적용'
        },
        {
            id: 6,
            language: 'MySQL',
            type: '함수',
            title: 'COUNT()',
            category: '집계 함수',
            description: '조건에 맞는 행의 개수를 반환합니다.',
            returnValue: '숫자'
        }
    ];

    return (
        <section className="search_section">
            <div className="search_panel">
                {/* 검색 및 필터 API는 나중에 직접 연결하세요. */}
                <form className="search_form" onSubmit={(event) => event.preventDefault()}>
                    <div className="search_input_wrap">
                        <span className="search_icon" aria-hidden="true">⌕</span>

                        <input
                            type="search"
                            name="keyword"
                            placeholder="메서드, 키워드, 설명으로 검색하기"
                            aria-label="단어 검색"
                        />
                    </div>

                    <select name="subcategory" aria-label="세부 카테고리">
                        <option value="all">모든 카테고리</option>
                        {/* API에서 가져온 카테고리 option을 추가할 위치 */}
                    </select>

                    <select name="sort" aria-label="정렬 방식">
                        <option value="popular">사용 빈도순</option>
                        <option value="nameAsc">이름 오름차순</option>
                        <option value="nameDesc">이름 내림차순</option>
                        <option value="newest">최신 등록순</option>
                    </select>
                </form>
            </div>

            <div className="library_heading">
                <div>
                    <p className="section_eyebrow">LIBRARY</p>
                    <h2>
                        {languages.includes(category)
                            ? `${category} 레퍼런스`
                            : category}
                    </h2>
                    <p className="section_description">
                        카테고리를 선택하거나 원하는 항목을 검색하세요.
                    </p>
                </div>

                <span className="preview_notice">미리보기 데이터</span>
            </div>

            <nav className="category_nav" aria-label="세부 카테고리">
                <button className="category_chip selected" type="button">
                    전체
                </button>
                <button className="category_chip" type="button">
                    String
                </button>
                <button className="category_chip" type="button">
                    Array
                </button>
                <button className="category_chip" type="button">
                    Hooks
                </button>
                <button className="category_chip" type="button">
                    ResponseEntity
                </button>
            </nav>

            <div className="list_heading">
                <h3>항목 목록</h3>
                <span>디자인 확인용 예시 카드 6개</span>
            </div>

            <div className="entry_grid">
                {previewEntries.map((entry) => (
                    <article className="entry_card" key={entry.id}>
                        <div className="entry_card_top">
                            <span className="entry_language">
                                {entry.language}
                            </span>
                            <span className="entry_type">
                                {entry.type}
                            </span>
                        </div>

                        <h4>{entry.title}</h4>
                        <p className="entry_description">{entry.description}</p>

                        <div className="entry_card_bottom">
                            <span className="entry_category">{entry.category}</span>
                            <span className="entry_return">
                                {entry.returnValue}
                            </span>
                        </div>
                    </article>
                ))}
            </div>
        </section>
    );
}

export default Search;
