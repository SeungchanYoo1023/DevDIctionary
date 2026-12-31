import { useEffect, useState } from 'react';
import { getEntryCounts } from '../api/counts';

const formatCount = count => count ? count.toLocaleString('ko-KR') : '-';

function Banner({ loggedIn, revision }) {
    const [counts, setCounts] = useState(null);

    // 즐겨찾기 변경이 성공하면 전체 통계만 다시 조회합니다.
    useEffect(() => {
        const controller = new AbortController();
        getEntryCounts(loggedIn, controller.signal)
            .then(setCounts)
            .catch(() => {
                if (!controller.signal.aborted) setCounts(null);
            });
        return () => controller.abort();
    }, [loggedIn, revision]);

    return (
        <section className="banner_box">
            <div className="banner_content">
                <p className="banner_eyebrow">
                    YOUR PERSONAL DEVELOPER REFERENCE
                </p>

                <h1>
                    코드가 기억나지 않을 때,
                    <br />
                    <span>바로 찾아보세요.</span>
                </h1>

                <p className="banner_description">
                    메서드, API, HTML 태그, CSS 속성, SQL 문법을
                    <br className="desktop_break" />
                    한곳에서 정리하는 나만의 개발 사전
                </p>
                <div className="banner_counts" aria-live="polite">
                    <span><strong>{formatCount(counts?.defaultCount)}</strong> 기본 항목</span>
                    {loggedIn && <>
                        <span><strong>{formatCount(counts?.personalCount)}</strong> 개인 항목</span>
                        <span><strong>{formatCount(counts?.favoriteCount)}</strong> 즐겨찾기</span>
                    </>}
                </div>
            </div>
        </section>
    );
}

export default Banner;
