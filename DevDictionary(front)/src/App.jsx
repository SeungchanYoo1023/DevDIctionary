import { useEffect, useState } from 'react';
import { BrowserRouter, matchPath, Navigate, Route, Routes, useLocation, useNavigate } from 'react-router';
import Header from './layout/Header';
import Main from './layout/Main';
import AuthPage from './components/AuthPage';
import AddVocab from './components/AddVocab';
import Search from './components/Search';
import CategoryDialog from './components/CategoryDialog';
import { getSession, signOut } from './api/auth';
import { getCategories, getSubcategories } from './api/categories';
import './reset.css';

function Dictionary() {
    const [session, setSession] = useState({ loading: true, user: null });
    const [catalog, setCatalog] = useState({ categories: [], error: '', loading: true });
    const [revision, setRevision] = useState(0);
    const [categoryDialog, setCategoryDialog] = useState(null);
    const [catalogRevision, setCatalogRevision] = useState(0);
    const refreshCatalog = () => setCatalogRevision(value => value + 1);
    const navigate = useNavigate();
    const [adding, setAdding] = useState(false);
    const [error, setError] = useState('');
    const { pathname } = useLocation();
    const user = session.user;

    // 세션이 만료되면 이전 계정의 목록과 열린 관리창을 함께 정리합니다.
    useEffect(() => {
        if (!user) return;
        function expireSession() {
            setCategoryDialog(null);
            setAdding(false);
            setCatalog({ categories: [], error: '', loading: true });
            setSession({ loading: false, user: null });
            navigate('/login?expired=1', { replace: true });
        }
        window.addEventListener('session-expired', expireSession);
        return () => window.removeEventListener('session-expired', expireSession);
    }, [navigate, user]);

    // 새로고침하거나 Google에서 돌아와도 Spring 세션을 기준으로 로그인 상태를 복원합니다.
    useEffect(() => {
        const controller = new AbortController();
        getSession(controller.signal)
            .then(({ user }) => setSession({ loading: false, user }))
            .catch(error => {
                if (!controller.signal.aborted) setSession({ loading: false, user: null, error: error.message });
            });
        return () => controller.abort();
    }, []);

    useEffect(() => {
        if (session.loading) return;
        const controller = new AbortController();
        const { signal } = controller;
        async function loadCatalog() {
            try {
                const categories = await getCategories(signal);
                const withChildren = await Promise.all(categories.map(async category => ({
                    ...category,
                    children: await getSubcategories(category.id, signal),
                })));
                setCatalog({ categories: withChildren, error: '', loading: false });
            } catch (error) {
                if (!controller.signal.aborted) setCatalog({ categories: [], error: error.message, loading: false });
            }
        }
        loadCatalog();
        return () => controller.abort();
    }, [session.loading, user, catalogRevision]);

    async function logout() {
        setError('');
        try {
            await signOut();
            setAdding(false);
            setCategoryDialog(null);
            setCatalog({ categories: [], error: '', loading: true });
            setSession({ loading: false, user: null });
            if (pathname.startsWith('/library/') && category?.personal) navigate('/');
        } catch (error) {
            setError(error.message);
        }
    }

    const category = catalog.categories.find(item => pathname === '/library/' + item.id);
    const scope = matchPath('/favorites', pathname) ? 'favorites' : matchPath('/mine', pathname) ? 'mine' : 'library';
    const title = scope === 'favorites' ? '즐겨찾기' : scope === 'mine' ? '내 사전'
        : category?.categoryName ?? '전체 라이브러리';
    const authPage = pathname === '/login' || pathname === '/signup';
    const saved = () => {
        setAdding(false);
        refreshCatalog();
        setRevision(value => value + 1);
    };
    const library = <Search key={pathname + ':' + user?.id + ':' + revision}
        title={title} scope={scope} category={category} categories={catalog.categories}
        loggedIn={Boolean(user)} ready={!session.loading && !catalog.loading &&
            (!pathname.startsWith('/library/') || Boolean(category))}
        onSave={saved} onCatalogChange={refreshCatalog} />;

    // 새로고침 시 기존 로그인 세션을 확인한 뒤 개인 페이지 접근을 결정합니다.
    const privateLibrary = session.loading ? null : user ? library : <Navigate to="/login" replace />;

    return (
        <div className="app_layout">
            <Header key={user?.id ?? 'guest'} categories={catalog.categories} loggedIn={Boolean(user)}
                onCategoryAdded={refreshCatalog} onCategoryAction={setCategoryDialog} />
            <Main title={authPage ? (pathname === '/login' ? '로그인' : '회원가입') : title}
                user={user} loading={session.loading} onAdd={authPage ? null : () => setAdding(true)}
                onLogout={logout}>
                {(error || session.error || (!authPage && catalog.error)) &&
                    <p className="form_error" role="alert">{error || session.error || catalog.error}</p>}
                <Routes>
                    <Route path="/" element={library} />
                    <Route path="/library/:categoryId" element={library} />
                    <Route path="/mine" element={privateLibrary} />
                    <Route path="/favorites" element={privateLibrary} />
                    <Route path="/login" element={<AuthPage key="login"
                        onLogin={user => setSession({ loading: false, user })} />} />
                    <Route path="/signup" element={<AuthPage key="signup" signup />} />
                    <Route path="*" element={<Navigate to="/" replace />} />
                </Routes>
            </Main>
            {adding && user && !authPage && <AddVocab categories={catalog.categories}
                categoryId={category?.id} onClose={() => setAdding(false)} onSave={saved} onCatalogChange={refreshCatalog} />}
            {categoryDialog && user && <CategoryDialog category={categoryDialog} userId={user.id}
                onClose={() => setCategoryDialog(null)} onSaved={remainingCategory => {
                    setRevision(value => value + 1);
                    if (!remainingCategory && pathname === '/library/' + categoryDialog.id) navigate('/');
                    setCategoryDialog(remainingCategory);
                    refreshCatalog();
                }} />}
        </div>
    );
}

export default function App() {
    return <BrowserRouter><Dictionary /></BrowserRouter>;
}
