import { BrowserRouter, Routes } from 'react-router';

import Header from './layout/Header';
import Main from './layout/Main';
import AddVocab from './components/AddVocab';

import CategoryProvider from './context/CategoryProvider';
import AuthProvider from './context/AuthProvider';
import VocabAddProvider from './context/VocabAddProvider';

import './reset.css';

function App() {
    return (
        <BrowserRouter>
            <CategoryProvider>
                <AuthProvider>
                    <VocabAddProvider>
                        <div className="app_layout">
                            <Header />

                            <Main>
                                {/* 나중에 Route 컴포넌트를 추가하세요. */}
                                <Routes />
                            </Main>

                            <AddVocab />
                        </div>
                    </VocabAddProvider>
                </AuthProvider>
            </CategoryProvider>
        </BrowserRouter>
    );
}

export default App;
