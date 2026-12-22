import { useEffect } from 'react'
export default function EntryDetail({ entry, onClose }) {
  useEffect(() => {
    if (!entry) return
    const onKey = e => { if (e.key === 'Escape') onClose() }
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [entry, onClose])
  if (!entry) return null
  return (
    <div className="modal-overlay" onMouseDown={e => { if (e.target === e.currentTarget) onClose() }}>
      <section role="dialog" aria-modal="true" aria-labelledby="entry-detail-title" className="detail-panel">
        <header className="modal-heading"><div className="detail-eyebrow">{entry.language} / {entry.category} <span className="entry-kind">{entry.type}</span></div><button className="icon-button" type="button" onClick={onClose} aria-label="상세창 닫기">×</button></header>
        <h2 id="entry-detail-title">{entry.title}</h2><p className="detail-description">{entry.description}</p>
        <div className="detail-info"><div><label>매개변수 / 입력값</label><p>{entry.params}</p></div><div><label>반환값</label><p>{entry.returns}</p></div></div>
        <div className="example-heading"><h3>Markdown 추가 설명</h3><span>UI 미리보기</span></div>
        <pre className="code-preview"><code>{entry.markdown}</code></pre>
        <p className="detail-note">실제 서비스에서는 API로 받은 Markdown을 렌더링할 수 있어요. 현재는 미리보기 데이터입니다.</p>
      </section>
    </div>
  )
}
