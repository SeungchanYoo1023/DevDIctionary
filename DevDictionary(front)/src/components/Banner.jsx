function Banner() {
    return (
        <section className="banner_box">
            <div className="banner_content">
                <p className="banner_eyebrow">
                    YOUR PERSONAL DEVELOPER REFERENCE
                </p>

                <h1>
                    코드가 기억나지 않을 때,
                    <br />
                    바로 찾아보세요.
                </h1>

                <p className="banner_description">
                    메서드, API, HTML 태그, CSS 속성, SQL 문법을
                    <br className="desktop_break" />
                    한곳에서 정리하는 나만의 개발 사전
                </p>
            </div>

            <div className="banner_graphic" aria-hidden="true">
                <div className="graphic_window">
                    <div className="window_dots">
                        <span />
                        <span />
                        <span />
                    </div>
                    <div className="window_code">
                        <span>const knowledge = [</span>
                        <span>  'Java', 'React',</span>
                        <span>  'Spring', 'MySQL'</span>
                        <span>];</span>
                    </div>
                </div>
            </div>
        </section>
    );
}

export default Banner;
