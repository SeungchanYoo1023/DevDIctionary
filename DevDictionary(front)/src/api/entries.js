import { BASE_URL, getErrorMessage } from './client';

// 검색 조건을 주소 뒤에 붙입니다. 예) /api/entry?page=0&sort=latest
export async function getEntries(query, signal) {
    const params = new URLSearchParams();
    params.set('page', query.page ?? 0);
    params.set('sort', query.sort || 'latest');
    if (query.keyword) params.set('keyword', query.keyword);
    if (query.subCategoryId) params.set('subCategoryId', query.subCategoryId);
    if (query.categoryId) params.set('categoryId', query.categoryId);
    if (query.personalOnly) params.set('personalOnly', 'true');

    const res = await fetch(BASE_URL + '/entry?' + params, {
        signal,
        credentials: 'include',
        cache: 'no-store',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res));
    }
    return res.json();
}

// 같은 번호의 공용 항목과 개인 항목을 sourceType으로 구분합니다.
export async function getEntry(id, sourceType, signal) {
    const res = await fetch(BASE_URL + '/entry/' + id + '?sourceType=' + sourceType, {
        signal,
        credentials: 'include',
        cache: 'no-store',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res));
    }
    return res.json();
}

// 개인 항목 등록
export async function createEntry(body) {
    const res = await fetch(BASE_URL + '/entry/new', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body),
        credentials: 'include',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res));
    }
    return res.json();
}

// 개인 항목 수정
export async function updateEntry(id, body) {
    const res = await fetch(BASE_URL + '/entry/' + id, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body),
        credentials: 'include',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res));
    }
    return res.json();
}

// 개인 항목 삭제
export async function deleteEntry(id) {
    const res = await fetch(BASE_URL + '/entry/' + id, {
        method: 'DELETE',
        credentials: 'include',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res));
    }
}

// 공용 항목의 개인 설명은 Markdown 문자열 그대로 보냅니다.
export async function updatePersonalContent(id, text) {
    const res = await fetch(BASE_URL + '/entry/' + id + '/content', {
        method: 'PUT',
        headers: { 'Content-Type': 'text/plain; charset=UTF-8' },
        body: text,
        credentials: 'include',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res));
    }
    return res.json();
}

// 개인 설명을 삭제하면 원래 항목 정보를 돌려받습니다.
export async function deletePersonalContent(id) {
    const res = await fetch(BASE_URL + '/entry/' + id + '/deleteContent', {
        method: 'DELETE',
        credentials: 'include',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res));
    }
    return res.json();
}
