import { useContext } from 'react';

import { vocabAddContext } from '../context/VocabAddProvider';
import '../css/Vocab.css';

function AddVocab() {
    const {isVocabAddActive,vocabAddActive} = useContext(vocabAddContext);

    return (
        <section
            className={
                isVocabAddActive
                    ? 'addVocab_box active'
                    : 'addVocab_box'
            }
            aria-hidden={!isVocabAddActive}
        >
            <div
                className="addVocab_inner_box"
                role="dialog"
                aria-modal="true"
                aria-labelledby="add_vocab_title"
            >
                <div className="addVocab_header">
                    <div>
                        <p className="section_eyebrow">MY REFERENCE</p>
                        <h2 id="add_vocab_title">새 항목 추가</h2>
                        <p>나중에 다시 찾기 쉽도록 정리해 보세요.</p>
                    </div>

                    <button
                        type="button"
                        className="modal_close_button"
                        onClick={vocabAddActive}
                        aria-label="닫기"
                    >
                    
                    </button>
                </div>

                {/* 저장 요청은 직접 구현하세요. 현재는 UI 전용입니다. */}
                <form className="addVocab_form" onSubmit={(event) => event.preventDefault()}>
                    <div className="form_row">
                        <label className="form_field">
                            <span>언어</span>
                            <select name="language" defaultValue="">
                                <option value="" disabled>언어 선택</option>
                                <option value="HTML">HTML</option>
                                <option value="CSS">CSS</option>
                                <option value="JavaScript">JavaScript</option>
                                <option value="React">React</option>
                                <option value="Java">Java</option>
                                <option value="Spring">Spring</option>
                                <option value="MySQL">MySQL</option>
                            </select>
                        </label>

                        <label className="form_field">
                            <span>카테고리</span>
                            <input
                                name="category"
                                type="text"
                                placeholder="예: String, Arrays, Hooks"
                            />
                        </label>
                    </div>

                    <div className="form_row">
                        <label className="form_field">
                            <span>타이틀</span>
                            <input
                                name="title"
                                type="text"
                                placeholder="예: Arrays.compare()"
                            />
                        </label>

                        <label className="form_field">
                            <span>종류</span>
                            <select name="type" defaultValue="">
                                <option value="" disabled>종류 선택</option>
                                <option value="method">메서드</option>
                                <option value="function">함수</option>
                                <option value="hook">Hook</option>
                                <option value="annotation">어노테이션</option>
                                <option value="tag">태그</option>
                                <option value="property">속성</option>
                                <option value="syntax">문법</option>
                                <option value="class">클래스</option>
                                <option value="other">기타</option>
                            </select>
                        </label>
                    </div>

                    <label className="form_field">
                        <span>설명</span>
                        <textarea
                            name="description"
                            rows={3}
                            placeholder="항목이 어떤 역할을 하는지 설명해 주세요."
                        />
                    </label>

                    <div className="form_row">
                        <label className="form_field">
                            <span>매개변수 / 입력값</span>
                            <input
                                name="parameters"
                                type="text"
                                placeholder="예: int[] a, int[] b"
                            />
                        </label>

                        <label className="form_field">
                            <span>반환값</span>
                            <input
                                name="returnValue"
                                type="text"
                                placeholder="예: int"
                            />
                        </label>
                    </div>

                    <label className="form_field">
                        <span>Markdown 추가설명</span>
                        <textarea
                            name="markdown"
                            rows={8}
                            className="markdown_input"
                            placeholder={'```java\nint[] a = {1, 2, 3};\nint[] b = {2, 3, 4};\nSystem.out.println(Arrays.compare(a, b)); // -1\n```'}
                        />
                        <small>코드 예시와 결과를 Markdown으로 작성할 수 있어요.</small>
                    </label>

                    <div className="form_actions">
                        <button
                            className="secondary_button"
                            type="button"
                            onClick={vocabAddActive}
                        >
                            취소
                        </button>

                        {/* 저장 기능을 구현한 후 submit 처리하세요. */}
                        <button className="primary_button" type="submit">
                            항목 저장 (연결 예정)
                        </button>
                    </div>
                </form>
            </div>
        </section>
    );
}

export default AddVocab;
