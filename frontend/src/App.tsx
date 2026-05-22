import { Navigate, Route, Routes } from 'react-router-dom';
import { Sidebar } from './components/layout/Sidebar';
import { Header } from './components/layout/Header';
import { Dashboard } from './pages/Dashboard';
import { Positions } from './pages/Positions';
import { Opinions } from './pages/Opinions';
import { Alerts } from './pages/Alerts';
import { News } from './pages/News';
import { Onchain } from './pages/OnchainPage';
import { Settings } from './pages/Settings';

export function App() {
  return (
    <div className="flex h-full">
      <Sidebar />
      <div className="flex-1 flex flex-col min-w-0">
        <Header />
        <main className="flex-1 overflow-auto">
          <Routes>
            <Route path="/" element={<Navigate to="/dashboard" replace />} />
            <Route path="/dashboard" element={<Dashboard />} />
            <Route path="/positions" element={<Positions />} />
            <Route path="/opinions" element={<Opinions />} />
            <Route path="/alerts" element={<Alerts />} />
            <Route path="/news" element={<News />} />
            <Route path="/onchain" element={<Onchain />} />
            <Route path="/settings" element={<Settings />} />
            <Route path="*" element={<Navigate to="/dashboard" replace />} />
          </Routes>
        </main>
      </div>
    </div>
  );
}
