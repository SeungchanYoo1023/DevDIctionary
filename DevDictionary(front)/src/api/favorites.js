import { BASE_URL, getErrorMessage } from './client';

// 현재 사용자가 즐겨찾기한 항목이 있는 세부 카테고리 번호만 가져옵니다.
export async function getFavoriteSubcategoryIds(signal) {
    const res = await fetch(BASE_URL + '/favorite/subcategories', {
        signal,
        credentials: 'include',
        cache: 'no-store',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res));
    }
    return res.json();
}

// 즐겨찾기 목록 조회
export async function getFavorites(query, signal) {
    const params = new URLSearchParams();
    params.set('page', query.page ?? 0);
    params.set('sort', query.sort || 'latest');
    if (query.keyword) params.set('keyword', query.keyword);
    if (query.subCategoryId) params.set('subCategoryId', query.subCategoryId);

    const res = await fetch(BASE_URL + '/favorite?' + params, {
        signal,
        credentials: 'include',
        cache: 'no-store',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res));
    }
    return res.json();
}

// 이미 즐겨찾기한 항목이면 DELETE로 해제하고, 아니면 POST로 등록합니다.
export async function toggleFavorite(entry) {
    const res = await fetch(BASE_URL + '/favorite/' + entry.id + '?entrySourceType=' + entry.sourceType, {
        method: entry.favorite ? 'DELETE' : 'POST',
        credentials: 'include',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res));
    }
}
