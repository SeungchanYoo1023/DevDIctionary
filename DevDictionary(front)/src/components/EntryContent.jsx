import { useState } from 'react';

function CodeExample({ language, code }) {
    const [notice, setNotice] = useState('');
    async function copy() {
        try {
            await navigator.clipboard.writeText(code);
            setNotice('복사됨');
        } catch {
            setNotice('복사 실패');
        }
    }
    return <div className="detail_code">
        <div className="detail_code_header">
            <span>{language ? language + ' 예제' : '코드 예제'}</span>
            <button className="detail_copy" type="button" onClick={copy}>▣ 코드 복사</button>
            <span role="status">{notice}</span>
        </div>
        <pre><code>{code}</code></pre>
    </div>;
}

function inline(text) {
    return text.split(/(\*\*[^*]+\*\*|`[^`]+`)/g).map((part, index) => {
        if (part.startsWith('**') && part.endsWith('**') && part.length > 4) {
            return <strong key={index}>{part.slice(2, -2)}</strong>;
        }
        if (part.startsWith('`') && part.endsWith('`') && part.length > 2) {
            return <code key={index}>{part.slice(1, -1)}</code>;
        }
        return part;
    });
}

export default function EntryContent({ content }) {
    if (!content?.trim()) return <div className="detail_empty" />;
    // 저장된 content의 fenced code와 기본 Markdown을 React 텍스트로 렌더링합니다.
    const blocks = content.split(/(^[ ]{0,3}```[^\n]*\r?\n[\s\S]*?^[ ]{0,3}```[ \t]*\r?$)/gm);
    return <div className="detail_markdown">
        {blocks.map((block, index) => {
            const fenced = block.match(/^[ ]{0,3}```([^\r\n]*)\r?\n([\s\S]*?)^[ ]{0,3}```[ \t]*\r?$/m);
            if (fenced) {
                return <CodeExample key={index} language={fenced[1].trim()} code={fenced[2].replace(/\r?\n$/, '')} />;
            }
            return block.trim().split(/\r?\n\s*\r?\n/).filter(Boolean).map((paragraph, line) => {
                const heading = paragraph.match(/^#{1,6}\s+([^\n]+)(?:\n([\s\S]*))?$/);
                const key = index + ':' + line;
                if (heading) return <div key={key}><h4>{inline(heading[1])}</h4>{heading[2] && <p>{inline(heading[2])}</p>}</div>;
                return <p key={key}>{inline(paragraph)}</p>;
            });
        })}
    </div>;
}
