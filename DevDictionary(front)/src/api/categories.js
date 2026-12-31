import { BASE_URL, getErrorMessage } from './client';

// 기술 스택 목록 조회
export async function getCategories(signal) {
    const res = await fetch(BASE_URL + '/categories', {
        signal,
        credentials: 'include',
        cache: 'no-store',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res));
    }
    return res.json();
}

// 기술 스택 등록 후 서버는 상태 코드 201만 보냅니다.
export async function createCategory(name) {
    const res = await fetch(BASE_URL + '/categories/new', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name }),
        credentials: 'include',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res));
    }
}

// 개인 기술 스택 삭제
export async function deleteCategory(id) {
    const res = await fetch(BASE_URL + '/categories/' + id, {
        method: 'DELETE',
        credentials: 'include',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res));
    }
}

// 선택한 기술 스택의 세부 카테고리 조회
export async function getSubcategories(id, signal) {
    const res = await fetch(BASE_URL + '/subcategory/' + id, {
        signal,
        credentials: 'include',
        cache: 'no-store',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res));
    }
    return res.json();
}

// 세부 카테고리 등록
export async function createSubcategory(id, name) {
    const res = await fetch(BASE_URL + '/subcategory/' + id + '/new', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name }),
        credentials: 'include',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res));
    }
    if (res.headers.get('content-type')?.includes('application/json')) {
        const created = await res.json();
        if (created?.id != null) return created;
    }

    // 저장 결과를 보내지 않는 이전 서버에서는 목록에서 다시 찾습니다.
    const items = await getSubcategories(id);
    const saved = items.find(item => item.name === name && item.id != null);
    if (!saved) throw new Error('등록된 세부 카테고리를 확인할 수 없습니다.');
    return saved;
}

// 개인 세부 카테고리 삭제
export async function deleteSubcategory(id) {
    const res = await fetch(BASE_URL + '/subcategory/' + id, {
        method: 'DELETE',
        credentials: 'include',
    });

    if (!res.ok) {
        throw new Error(await getErrorMessage(res));
    }
}
