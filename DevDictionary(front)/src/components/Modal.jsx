import { useEffect, useId, useRef } from 'react';
import '../css/Vocab.css';

// 네이티브 dialog가 포커스와 Escape를 관리하고 바깥 클릭은 별도로 처리합니다.
export default function Modal({ title, onClose, busy = false, compact = false, eyebrow, children }) {
    const dialog = useRef(null);
    const titleId = useId();
    useEffect(() => {
        const element = dialog.current;
        element.showModal();
        const previous = document.body.style.overflow;
        document.body.style.overflow = 'hidden';
        return () => {
            document.body.style.overflow = previous;
            element.close();
        };
    }, []);

    return (
        <dialog ref={dialog} className={'dictionary_dialog' + (compact ? ' compact_dialog' : '')} aria-labelledby={titleId}
            onCancel={event => { event.preventDefault(); if (!busy) onClose(); }}
            onClick={event => { if (event.target === event.currentTarget && !busy) onClose(); }}>
            <div className="dialog_body">
                <header className="addVocab_header">
                    <div>
                        {eyebrow && <p className="detail_eyebrow">{eyebrow}</p>}
                        <h2 id={titleId}>{title}</h2>
                    </div>
                    <button type="button" className="modal_close_button" aria-label="닫기"
                        disabled={busy} onClick={onClose}>×</button>
                </header>
                {children}
            </div>
        </dialog>
    );
}
