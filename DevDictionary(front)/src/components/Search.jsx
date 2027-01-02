import { useEffect, useState } from 'react';
import { Link } from 'react-router';
import { getEntries } from '../api/entries';
import { getTotal } from '../api/counts';
import { getFavorites, getFavoriteSubcategoryIds, toggleFavorite } from '../api/favorites';
import Banner from './Banner';
import EntryDetail from './EntryDetail';

const entryKey = entry => entry.sourceType + ':' + entry.id;

export default function Search({ title, scope, category, categories, loggedIn, ready, onSave, onCatalogChange }) {
    const [keyword, setKeyword] = useState('');
    const [subcategory, setSubcategory] = useState('');
    const [sort, setSort] = useState('latest');
    const [expand, setExpand] = useState(false);
    const [result, setResult] = useState(null);
    const [revision, setRevision] = useState(0);
    const [favoriteIds, setFavoriteIds] = useState([]);
    const [filterError, setFilterError] = useState('');

    // 검색어와 페이지에 관계없이 즐겨찾기 등록·해제 시에만 필터 목록을 다시 확인합니다.
    useEffect(() => {
        if (scope !== 'favorites') return;
        const controller = new AbortController();
        getFavoriteSubcategoryIds(controller.signal).then(ids => {
            if (controller.signal.aborted) return;
            setFavoriteIds(ids);
            setFilterError('');
            // 선택한 세부 카테고리의 마지막 즐겨찾기를 해제하면 전체로 돌아갑니다.
            setSubcategory(current => ids.includes(Number(current)) ? current : '');
        }).catch(() => {
            if (!controller.signal.aborted) setFilterError('즐겨찾기 세부 카테고리를 불러오지 못했습니다.');
        });
        return () => controller.abort();
    }, [scope, revision]);

    const allSubcategories = category?.children ?? categories.flatMap(item => item.children);
    // 내 사전은 직접 만든 분류만, 즐겨찾기는 실제로 담아 둔 항목의 분류만 표시합니다.
    const subcategories = allSubcategories.filter(item => {
        if (scope === 'mine') return item.personal;
        if (scope === 'favorites') return favoriteIds.includes(item.id);
        return true;
    });
    const filters = scope === 'favorites'
        ? { subCategoryId: subcategory, keyword: keyword.trim(), sort }
        : { categoryId: category?.id, subCategoryId: subcategory, keyword: keyword.trim(),
            sort, personalOnly: scope === 'mine' };
    // 검색 조건이 바뀌면 새 응답이 도착할 때까지 이전 건수를 숨깁니다.
    const query = JSON.stringify(filters);
    const total = result?.query === query ? result.totalElements : null;

    return (
        <>
            <Banner loggedIn={loggedIn} revision={revision} />
            <section className="search_section" aria-label={title}>
                <div className="search_panel">
                    <div className="search_form">
                        <label className="search_input_wrap">
                            <span className="search_icon" aria-hidden="true">⌕</span>
                            <input type="search" aria-label="항목 검색"
                                placeholder="항목 이름, 내용 검색"
                                value={keyword} onChange={event => setKeyword(event.target.value)} />
                        </label>
                        <select value={subcategory} onChange={event => setSubcategory(event.target.value)} aria-label="세부 카테고리">
                            <option value="">전체 카테고리</option>
                            {subcategories.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}
                        </select>
                        <select value={sort} onChange={event => setSort(event.target.value)} aria-label="정렬 방식">
                            <option value="latest">최신순</option>
                            <option value="oldest">오래된 순</option>
                            <option value="byName">이름순</option>
                        </select>
                    </div>
                </div>
                <div className="library_heading">
                    <div>
                        <h2>{category ? title + ' 레퍼런스' : title}</h2>
                        <p className="section_description">카테고리를 선택하거나 원하는 항목을 검색하세요.</p>
                    </div>
                    <span className="result_count" aria-live="polite">{total ? total.toLocaleString('ko-KR') + '개' : '-'}</span>
                </div>
                {filterError && <p className="form_error" role="alert">{filterError}</p>}
                {subcategories.length > 0 &&
                    <nav className="category_nav" aria-label="세부 카테고리 필터">
                        <button className={'category_chip' + (!subcategory ? ' selected' : '')} onClick={() => setSubcategory('')}>전체</button>
                        {subcategories.slice(0, expand ? undefined : 10).map(item =>
                            <button key={item.id} className={'category_chip' + (subcategory === String(item.id) ? ' selected' : '')}
                                onClick={() => setSubcategory(String(item.id))}>{item.name}</button>
                        )}
                        {subcategories.length > 10 && <button className="category_chip" onClick={() => setExpand(value => !value)}>
                            {expand ? '카테고리 접기' : '전체 카테고리 보기 ＋' + (subcategories.length - 10)}
                        </button>}
                    </nav>}
                {ready && <EntryList key={query} query={query}
                    onResult={setResult} onFavoriteChange={() => setRevision(value => value + 1)}
                    scope={scope} loggedIn={loggedIn} categories={categories} onSave={onSave} onCatalogChange={onCatalogChange} />}
            </section>
        </>
    );
}

function LoginNotice() {
    return <div className="pagination"><Link to="/login">로그인 후 항목을 불러올수 있습니다.</Link></div>;
}

function EntryList({ scope, query, onResult, onFavoriteChange, loggedIn, categories, onSave, onCatalogChange }) {
    const [entries, setEntries] = useState([]);
    const [page, setPage] = useState(0);
    const [hasNext, setHasNext] = useState(false);
    const [loading, setLoading] = useState(true);
    const [retry, setRetry] = useState(0);
    const [error, setError] = useState('');
    const [favoritePending, setFavoritePending] = useState(null);
    const [detail, setDetail] = useState(null);

    // 필터가 바뀌면 목록을 새로 시작하고 더보기에서는 다음 48개를 이어 붙입니다.
    useEffect(() => {
        const controller = new AbortController();
        const timer = setTimeout(async () => {
            try {
                const load = scope === 'favorites' ? getFavorites : getEntries;
                const filters = JSON.parse(query);
                const result = await load({ ...filters, page }, controller.signal);
                if (controller.signal.aborted) return;
                setEntries(previous => page === 0 ? result.content : [
                    ...previous, ...result.content.filter(item => !previous.some(entry => entryKey(entry) === entryKey(item))),
                ]);
                setHasNext(result.hasNext);
                if (page === 0 || result.totalElements != null) {
                    const totalElements = await getTotal(load, filters, page, result, controller.signal);
                    if (!controller.signal.aborted) onResult({ query, totalElements });
                }
            } catch (error) {
                if (!controller.signal.aborted) setError(error.message);
            } finally {
                if (!controller.signal.aborted) setLoading(false);
            }
        }, page === 0 ? 180 : 0);
        return () => {
            clearTimeout(timer);
            controller.abort();
        };
    }, [query, page, scope, retry, onResult]);

    async function changeFavorite(entry) {
        setFavoritePending(entryKey(entry));
        setError('');
        try {
            await toggleFavorite(entry);
            onFavoriteChange();
            setDetail(previous => previous && entryKey(previous) === entryKey(entry)
                ? { ...previous, favorite: !entry.favorite } : previous);
            if (scope === 'favorites') {
                // 즐겨찾기 삭제로 페이지 경계가 바뀌므로 첫 페이지부터 다시 불러옵니다.
                setLoading(true);
                setPage(0);
                setRetry(value => value + 1);
            } else {
                setEntries(previous => previous.map(item => entryKey(item) === entryKey(entry)
                    ? { ...item, favorite: !entry.favorite } : item));
            }
        } catch (error) {
            setError(error.message);
            return error.message;
        } finally {
            setFavoritePending(null);
        }
    }

    return (
        <>
            <div className="entry_grid">
                {entries.map(entry => {
                    const categoryName = categories.find(item => item.children.some(child => child.id === entry.subCategoryId))?.categoryName;
                    return <article className="entry_card" key={entryKey(entry)}>
                        <header className="entry_card_header">
                            <div className="entry_card_top">
                                <span className="entry_language">{categoryName}</span>
                                {loggedIn && <button type="button" className="favorite_button"
                                    aria-label={entry.favorite ? '즐겨찾기 해제' : '즐겨찾기 등록'}
                                    aria-pressed={entry.favorite} disabled={favoritePending !== null || loading}
                                    onClick={() => changeFavorite(entry)}>{entry.favorite ? '★' : '☆'}</button>}
                            </div>
                            <span className="entry_subcategory">{entry.subCategoryName}</span>
                        </header>
                        {/* 상세 버튼이 카드 전체를 덮으므로 전체 분류명도 이 버튼에 표시합니다. */}
                        <h4><button className="entry_open" onClick={() => setDetail(entry)}
                            title={[categoryName, entry.subCategoryName].filter(Boolean).join(' · ')}>{entry.title}</button></h4>
                        <p className="entry_description">{entry.description}</p>
                        <div className="entry_card_bottom"><span>{entry.type}</span>
                            {entry.sourceType === 'PERSONAL' && <span>내 항목</span>}</div>
                    </article>;
                })}
            </div>
            <div className="pagination" aria-live="polite">
                {error && <p className="form_error" role="alert">{error}</p>}
                {loading && <p>항목을 불러오는 중…</p>}
                {!loading && !error && entries.length === 0 && <p>표시할 항목이 없습니다.</p>}
                {!loading && error && <button className="secondary_button" onClick={() => {
                    setError('');
                    setLoading(true);
                    setRetry(value => value + 1);
                }}>다시 시도</button>}
                {loggedIn && hasNext && !error && <button className="secondary_button" disabled={loading || favoritePending !== null}
                    onClick={() => { setLoading(true); setPage(value => value + 1); }}>더보기</button>}
            </div>
            {!loggedIn && hasNext && <LoginNotice />}
            {detail && <EntryDetail key={entryKey(detail)} item={detail} categories={categories}
                loggedIn={loggedIn} onClose={() => setDetail(null)} onSave={onSave} onCatalogChange={onCatalogChange}
                favoritePending={favoritePending !== null} onFavorite={changeFavorite} />}
        </>
    );
}
