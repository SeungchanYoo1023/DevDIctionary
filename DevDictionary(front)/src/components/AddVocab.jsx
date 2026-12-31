import { useState } from 'react';
import { createSubcategory } from '../api/categories';
import { createEntry, updateEntry } from '../api/entries';
import Modal from './Modal';

const types = ['메서드', '함수', 'Hook', '컴포넌트', '어노테이션', '태그', '속성', '문법', '클래스', '기타'];

export function EntryForm({ categories, initial, categoryId, onSave, onClose, busy, setBusy, onCatalogChange }) {
    const originalCategory = categories.find(item => item.children.some(child => child.id === initial?.subCategoryId));
    const [selected, setSelected] = useState(String(originalCategory?.id ?? categoryId ?? categories[0]?.id ?? ''));
    const [subcategoryId, setSubcategoryId] = useState(String(initial?.subCategoryId ?? ''));
    const [created, setCreated] = useState([]);
    const [direct, setDirect] = useState(false);
    const [name, setName] = useState('');
    const [subcategoryError, setSubcategoryError] = useState('');
    const [error, setError] = useState('');
    const children = categories.find(category => String(category.id) === selected)?.children ?? [];
    const options = [
        ...children,
        ...created.filter(item => String(item.categoryId) === selected && !children.some(child => child.id === item.id)),
    ];

    async function addSubcategory() {
        const trimmed = name.trim();
        if (!trimmed || trimmed.length > 20) {
            setSubcategoryError('세부 카테고리 이름을 1~20자로 입력해 주세요.');
            return;
        }
        setBusy(true);
        setSubcategoryError('');
        try {
            // 생성 응답의 ID를 바로 선택해 같은 이름의 기존 항목과 구분합니다.
            const item = options.find(option => option.name === trimmed) ?? await createSubcategory(selected, trimmed);
            setCreated(previous => [...previous.filter(option => option.id !== item.id), { ...item, categoryId: selected }]);
            setSubcategoryId(String(item.id));
            setDirect(false);
            setName('');
            onCatalogChange();
        } catch {
            setSubcategoryError('세부 카테고리 저장에 실패했습니다. 다시 시도해 주세요.');
        } finally {
            setBusy(false);
        }
    }

    async function submit(event) {
        event.preventDefault();
        const data = Object.fromEntries(new FormData(event.currentTarget));
        if (!subcategoryId || direct) return;
        setBusy(true);
        setError('');
        try {
            const body = {
                categoryId: Number(selected), subCategoryId: Number(subcategoryId), title: data.title.trim(),
                type: data.type, description: data.description, parameter: data.parameter,
                returnValue: data.returnValue, content: data.content,
            };
            if (initial) await updateEntry(initial.id, body);
            else await createEntry(body);
            onSave();
        } catch (error) {
            setError(error.message);
        } finally {
            setBusy(false);
        }
    }

    return (
        <form className="addVocab_form" onSubmit={submit}>
            <div className="form_row">
                <label className="form_field"><span>기술 스택</span>
                    <select required value={selected} disabled={busy} onChange={event => {
                        setSelected(event.target.value);
                        setSubcategoryId('');
                        setSubcategoryError('');
                        setDirect(false);
                        setName('');
                        setError('');
                    }}>
                        {!categories.length && <option value="">카테고리를 불러오는 중</option>}
                        {categories.map(category => <option key={category.id} value={category.id}>{category.categoryName}</option>)}
                    </select>
                </label>
                <div className="form_field">
                    <span>세부 카테고리</span>
                    {direct ? <div className="subcategory_controls">
                        <input aria-label="새 세부 카테고리 이름" placeholder="예: Custom Hooks" maxLength={20}
                            autoFocus disabled={busy} value={name} aria-invalid={Boolean(subcategoryError)}
                            onChange={event => {
                                setName(event.target.value);
                                setSubcategoryError('');
                            }}
                            onKeyDown={event => {
                                if (event.key === 'Enter' && !event.nativeEvent.isComposing) {
                                    event.preventDefault();
                                    addSubcategory();
                                }
                            }} />
                        <button type="button" className="primary_button" disabled={busy || !name.trim()}
                            onClick={addSubcategory}>추가</button>
                        <button type="button" className="secondary_button" disabled={busy}
                            onClick={() => setDirect(false)}>취소</button>
                    </div> : <div className="subcategory_controls">
                        <select aria-label="세부 카테고리" required disabled={busy || !selected}
                            value={subcategoryId} onChange={event => setSubcategoryId(event.target.value)}>
                            <option value="">{options.length ? '세부 카테고리 선택' : '등록된 세부 카테고리 없음'}</option>
                            {options.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}
                        </select>
                        <button type="button" className="secondary_button" disabled={busy || !selected}
                            onClick={() => {
                                setName('');
                                setSubcategoryError('');
                                setDirect(true);
                            }}>+추가</button>
                    </div>}
                    {direct && subcategoryError && <p className="form_error" role="alert">{subcategoryError}</p>}
                </div>
            </div>
            <label className="form_field"><span>항목 이름</span>
                <input name="title" required maxLength={200} defaultValue={initial?.title} placeholder="예: String.substring()" /></label>
            <label className="form_field"><span>종류</span>
                <select name="type" defaultValue={initial?.type ?? types[0]}>
                    {initial?.type && !types.includes(initial.type) && <option>{initial.type}</option>}
                    {types.map(type => <option key={type}>{type}</option>)}
                </select>
            </label>
            <label className="form_field"><span>기능 설명</span><textarea name="description" rows={3} defaultValue={initial?.description} /></label>
            <div className="form_row">
                <label className="form_field"><span>입력값 / 매개변수</span><input name="parameter" defaultValue={initial?.parameter} /></label>
                <label className="form_field"><span>반환값 / 결과</span><input name="returnValue" defaultValue={initial?.returnValue} /></label>
            </div>
            <label className="form_field"><span>코드 예제 및 추가 설명 (Markdown)</span>
                <textarea name="content" rows={8} className="markdown_input" defaultValue={initial?.content}
                    placeholder="코드 예제, 참고 링크, 추가 설명을 입력하세요." />
            </label>
            {error && <p className="form_error" role="alert">{error}</p>}
            <div className="form_actions">
                <button type="button" className="secondary_button" disabled={busy} onClick={onClose}>취소</button>
                <button className="primary_button" disabled={busy || !subcategoryId || direct}>{busy ? '저장 중…' : '항목 저장'}</button>
            </div>
        </form>
    );
}

export default function AddVocab({ categories, categoryId, onClose, onSave, onCatalogChange }) {
    const [busy, setBusy] = useState(false);
    return <Modal title="새 항목 추가" onClose={onClose} busy={busy}>
        <EntryForm {...{ categories, categoryId, onClose, onSave, busy, setBusy, onCatalogChange }} />
    </Modal>;
}
