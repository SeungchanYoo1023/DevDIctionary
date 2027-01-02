import { useState } from 'react';
import { deleteCategory, deleteSubcategory } from '../api/categories';
import { getSession } from '../api/auth';
import Modal from './Modal';

// 아이콘은 장식용이며 삭제 버튼의 이름은 aria-label로 제공합니다.
function CategoryIcon({ type }) {
    const paths = {
        layers: 'M2 7l10-5 10 5-10 5ZM2 12l10 5 10-5M2 17l10 5 10-5',
        folder: 'M2 7V5a1 1 0 0 1 1-1h6l3 3h9a1 1 0 0 1 1 1v11a1 1 0 0 1-1 1H3a1 1 0 0 1-1-1ZM2 10h20',
        trash: 'M3 6h18M9 6V3h6v3M5 6l1 15h12l1-15M10 10v7m4-7v7',
    };
    return <svg aria-hidden="true" width="18" height="18" viewBox="0 0 24 24" fill="none"
        stroke="currentColor" strokeWidth="1.65" strokeLinecap="round" strokeLinejoin="round">
        <path d={paths[type]} />
    </svg>;
}

export default function CategoryDialog({ category, userId, onClose, onSaved }) {
    // 사이드바와 같은 세션에서 조회한 목록을 사용하고 삭제 권한은 서버에서 다시 검사합니다.
    const personalChildren = category.children.filter(item => item.personal === true);
    const [target, setTarget] = useState(null);
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState('');

    async function remove() {
        setBusy(true);
        setError('');
        try {
            // 서버 재시작이나 다른 탭에서의 로그아웃으로 세션이 바뀌었는지 확인합니다.
            const session = await getSession();
            if (session.user?.id !== userId) {
                window.dispatchEvent(new Event('session-expired'));
                return;
            }
            if (target === category) {
                await deleteCategory(category.id);
                onSaved(null);
            } else {
                await deleteSubcategory(target.id);
                // 삭제한 세부 항목만 제외하고 열린 팝업을 관리 목록으로 되돌립니다.
                setTarget(null);
                onSaved({
                    ...category,
                    children: category.children.filter(item => item.id !== target.id),
                });
            }
        } catch (error) {
            setError(error.message);
        } finally {
            setBusy(false);
        }
    }

    const title = target === category ? '카테고리 삭제' : target ? '세부 카테고리 삭제' :
        <span className="category_title">
            <span className="category_badge"><CategoryIcon type="layers" /></span>
            <span>{category.categoryName}
                <small>{category.personal ? '개인 카테고리 관리' : '공용 카테고리 관리'}</small>
            </span>
        </span>;
    return <Modal title={title} eyebrow={target && category.categoryName} onClose={onClose} busy={busy} compact>
        {!target && <section className="category_management">
            <h3>내 세부 카테고리 <span>{personalChildren.length}</span></h3>
            {personalChildren.length === 0 && <p>직접 등록한 세부 카테고리가 없습니다.</p>}
            <ul className="subcategory_management">
                {personalChildren.map(item => <li key={item.id}>
                    <CategoryIcon type="folder" />
                    <span>{item.name}</span>
                    <button aria-label={item.name + ' 삭제'} title={item.name + ' 삭제'}
                        onClick={() => setTarget(item)}><CategoryIcon type="trash" /></button>
                </li>)}
            </ul>
            <div className="form_actions">
                {category.personal && <button className="danger_button" onClick={() => setTarget(category)}>
                    <CategoryIcon type="trash" /> 카테고리 삭제
                </button>}
                <button className="primary_button" onClick={onClose}>닫기</button>
            </div>
        </section>}
        {target && <section className="delete_confirmation">
            <div className="delete_summary">
                <h3>‘{target === category ? category.categoryName : target.name}’ 삭제를 진행할까요?</h3>
                <p>{target === category ? '하위 세부 카테고리, 개인 항목과 관련 즐겨찾기도 함께 삭제됩니다.'
                    : '이 안의 개인 항목과 관련 즐겨찾기도 함께 삭제됩니다.'}</p>
            </div>
            <div className="form_actions">
                <button className="secondary_button" onClick={() => { setTarget(null); setError(''); }} disabled={busy}>취소</button>
                <button className="secondary_button danger_button" onClick={remove} disabled={busy}>{busy ? '삭제 중…' : '삭제'}</button>
            </div>
        </section>}
        {error && <p className="form_error" role="alert">{error}</p>}
    </Modal>;
}
