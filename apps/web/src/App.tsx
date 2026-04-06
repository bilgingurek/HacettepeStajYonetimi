import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { ThemeProvider } from './design-system';
import { AuthProvider } from './features/auth/AuthContext';
import { ProtectedRoute } from './components/ProtectedRoute';
import { LoginPage } from './pages/LoginPage';
import { ForgotPasswordPage } from './pages/ForgotPasswordPage';
import { SetPasswordPage } from './pages/SetPasswordPage';
import { DashboardPlaceholder } from './pages/DashboardPlaceholder';
import { TermsPage } from './pages/TermsPage';
import { PrivacyPage } from './pages/PrivacyPage';
import { ContactPage } from './pages/ContactPage';
import { HelpPage } from './pages/HelpPage';
import { AkademisyenLoginPage } from './pages/AkademisyenLoginPage';
import { TALoginPage } from './pages/TALoginPage';
import { RegisterPage } from './pages/RegisterPage';

function App() {
  return (
    <ThemeProvider>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            <Route path="/login" element={<LoginPage />} />
            <Route path="/forgot-password" element={<ForgotPasswordPage />} />
            <Route path="/set-password" element={<SetPasswordPage />} />
            <Route path="/terms" element={<TermsPage />} />
            <Route path="/privacy" element={<PrivacyPage />} />
            <Route path="/contact" element={<ContactPage />} />
            <Route path="/help" element={<HelpPage />} />
            <Route path="/akademisyen-giris" element={<AkademisyenLoginPage />} />
            <Route path="/ta-giris" element={<TALoginPage />} />
            <Route path="/register" element={<RegisterPage />} />

            <Route element={<ProtectedRoute />}>
              {/* Role-based dashboards — will be replaced with real pages */}
              <Route path="/student/dashboard" element={<DashboardPlaceholder />} />
              <Route path="/coordinator/dashboard" element={<DashboardPlaceholder />} />
              <Route path="/supervisor/dashboard" element={<DashboardPlaceholder />} />
              <Route path="/admin/dashboard" element={<DashboardPlaceholder />} />
              <Route path="/ta/dashboard" element={<DashboardPlaceholder />} />
            </Route>

            <Route path="*" element={<Navigate to="/login" replace />} />
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </ThemeProvider>
  );
}

export default App;
