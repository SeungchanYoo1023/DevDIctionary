import { useState } from 'react';
import { deleteCategory, deleteSubcategory } from '../api/categories';
import { getSession } from '../api/auth';
import Modal from './Modal';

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

    const title = target === category ? '카테고리 삭제' : target ? '세부 카테고리 삭제' : '카테고리 관리';
    return <Modal title={title} eyebrow={category.categoryName} onClose={onClose} busy={busy} compact>
        {!target && <section className="category_management">
            <h3>세부 카테고리 관리</h3>
            {personalChildren.length === 0 && <p>직접 등록한 세부 카테고리가 없습니다.</p>}
            <ul className="subcategory_management">
                {personalChildren.map(item => <li key={item.id}>
                    <span>{item.name}</span>
                    <button className="secondary_button danger_button" aria-label={item.name + ' 삭제'}
                        onClick={() => setTarget(item)}>삭제</button>
                </li>)}
            </ul>
            {category.personal && <div className="form_actions">
                <button className="secondary_button danger_button" onClick={() => setTarget(category)}>
                    카테고리 삭제
                </button>
            </div>}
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
