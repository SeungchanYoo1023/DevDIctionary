import { useEffect, useState } from 'react';
import { deleteEntry, deletePersonalContent, getEntry, updatePersonalContent } from '../api/entries';
import Modal from './Modal';
import { EntryForm } from './AddVocab';
import EntryContent from './EntryContent';

export default function EntryDetail({
    item, categories, loggedIn, onClose, onSave, onCatalogChange, onFavorite, favoritePending,
}) {
    const [entry, setEntry] = useState(null);
    const [error, setError] = useState('');
    const [editing, setEditing] = useState(false);
    const [busy, setBusy] = useState(false);
    const { id, sourceType } = item;
    const personal = sourceType === 'PERSONAL';
    const category = categories.find(category => category.children.some(child => child.id === item.subCategoryId));
    const eyebrow = [category?.categoryName, entry?.subCategoryName ?? item.subCategoryName, entry?.type ?? item.type]
        .filter(Boolean).join(' / ');

    useEffect(() => {
        const controller = new AbortController();
        getEntry(id, sourceType, controller.signal)
            .then(setEntry)
            .catch(error => { if (!controller.signal.aborted) setError(error.message); });
        return () => controller.abort();
    }, [id, sourceType]);

    async function mutate(action) {
        setBusy(true);
        setError('');
        try {
            const result = await action();
            if (personal) onSave();
            else {
                // 개인 수정본 삭제 응답에는 공용 원본 내용이 들어 있습니다.
                setEntry(result);
                setEditing(false);
            }
        } catch (error) {
            setError(error.message);
        } finally {
            setBusy(false);
        }
    }

    return (
        <Modal title={entry?.title ?? item.title} eyebrow={eyebrow} onClose={onClose} busy={busy}>
            {error && <p className="form_error" role="alert">{error}</p>}
            {!entry && !error && <p role="status">상세를 불러오는 중…</p>}
            {entry && (personal && editing ? <EntryForm categories={categories} initial={entry}
                onSave={onSave} onCatalogChange={onCatalogChange} onClose={() => setEditing(false)} busy={busy} setBusy={setBusy} /> : <>
                <dl className="detail_info">
                    <div><dt>설명</dt><dd>{entry.description}</dd></div>
                    <div><dt>입력값 · 매개변수</dt><dd>{entry.parameter}</dd></div>
                    <div><dt>반환값 · 결과</dt><dd>{entry.returnValue}</dd></div>
                </dl>
                <div className="detail_content_header">
                    <h3>{entry.personalEntryId ? '내용 · 내 수정본' : '내용 · MARKDOWN'}</h3>
                    {!personal && loggedIn && !editing && <div className="detail_actions">
                        <button className="secondary_button" aria-label="내 내용 수정" title="내 내용 수정"
                            disabled={busy} onClick={() => { setError(''); setEditing(true); }}>✎</button>
                        <button className="secondary_button" aria-label="내 수정본 삭제" title="내 수정본 삭제"
                            disabled={busy || !entry.personalEntryId}
                            onClick={() => {
                                if (window.confirm('내 수정본을 삭제하고 공용 내용을 표시할까요?')) {
                                    mutate(() => deletePersonalContent(id));
                                }
                            }}>🗑</button>
                    </div>}
                </div>
                {editing ? <form className="addVocab_form" onSubmit={event => {
                    event.preventDefault();
                    const content = new FormData(event.currentTarget).get('content');
                    mutate(() => updatePersonalContent(id, content));
                }}>
                    <label className="form_field"><span>내 내용 (Markdown)</span>
                        <textarea name="content" rows={10} defaultValue={entry.content} /></label>
                    <div className="form_actions">
                        <button type="button" className="secondary_button" disabled={busy} onClick={() => setEditing(false)}>취소</button>
                        <button className="primary_button" disabled={busy}>저장</button>
                    </div>
                </form> : <EntryContent content={entry.content} />}
                {loggedIn && !editing && <div className="form_actions detail_footer">
                    <button className="secondary_button detail_favorite" disabled={busy || favoritePending}
                        aria-pressed={item.favorite} onClick={async () => {
                            setError('');
                            const failure = await onFavorite(item);
                            if (failure) setError(failure);
                        }}>{item.favorite ? '★ 즐겨찾기 해제' : '☆ 즐겨찾기 등록'}</button>
                    {personal && <>
                        <button className="secondary_button" disabled={busy}
                            onClick={() => { setError(''); setEditing(true); }}>수정</button>
                        <button className="secondary_button danger_button" disabled={busy}
                            onClick={() => {
                                if (window.confirm('이 개인 항목을 삭제할까요?')) mutate(() => deleteEntry(id));
                            }}>삭제</button>
                    </>}
                </div>}
            </>)}
        </Modal>
    );
}
