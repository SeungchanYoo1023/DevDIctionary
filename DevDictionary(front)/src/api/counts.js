import { BASE_URL, getErrorMessage } from './client';
import { getEntries } from './entries';
import { getFavorites } from './favorites';

// 이전 Spring 응답에는 totalElements가 없어 마지막 페이지의 위치와 길이로 계산합니다.
export async function getTotal(load, query, page, result, signal) {
    if (result.totalElements != null) return result.totalElements;
    const size = 48;
    if (!result.hasNext) return page * size + result.content.length;

    // 모든 페이지를 내려받지 않도록 탐색 범위를 두 배씩 늘린 뒤 좁힙니다.
    let low = page + 1;
    let high = low;
    while (low <= high) {
        const mid = Math.floor((low + high) / 2);
        const next = await load({ ...query, page: mid }, signal);
        if (next.totalElements != null) return next.totalElements;
        if (!next.content.length) {
            high = mid - 1;
        } else if (!next.hasNext) {
            return mid * size + next.content.length;
        } else {
            low = mid + 1;
            if (mid === high) high = mid * 2;
        }
    }
    return low * size;
}

async function countList(load, query, signal) {
    const first = await load({ ...query, page: 0 }, signal);
    return getTotal(load, query, 0, first, signal);
}

// 이전 서버에서도 지원하는 이름순으로 목록을 조회해 개수를 구합니다.
async function getOldServerCounts(loggedIn, signal) {
    const all = countList(getEntries, { sort: 'byName' }, signal);
    if (!loggedIn) return { defaultCount: await all };
    const [total, personalCount, favoriteCount] = await Promise.all([
        all,
        countList(getEntries, { sort: 'byName', personalOnly: true }, signal),
        countList(getFavorites, { sort: 'latest' }, signal),
    ]);
    return { defaultCount: total - personalCount, personalCount, favoriteCount };
}

// 배너에 표시할 기본 항목, 개인 항목, 즐겨찾기 개수 조회
export async function getEntryCounts(loggedIn, signal) {
    const res = await fetch(BASE_URL + '/entry/counts', {
        signal,
        credentials: 'include',
        cache: 'no-store',
    });

    if (!res.ok) {
        if (res.status === 400 || res.status === 404) {
            return getOldServerCounts(loggedIn, signal);
        }
        throw new Error(await getErrorMessage(res));
    }
    return res.json();
}
