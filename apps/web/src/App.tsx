import { BrowserRouter } from 'react-router-dom';
import { ThemeProvider } from './design-system';
import { AuthProvider } from './features/auth/AuthContext';
import { AppRouter } from './app/AppRouter';

function App() {
    return (
        <BrowserRouter>
            <ThemeProvider>
                <AuthProvider>
                    <AppRouter />
                </AuthProvider>
            </ThemeProvider>
        </BrowserRouter>
    );
}

export default App;
