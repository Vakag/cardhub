import { Link, Route, Routes } from 'react-router-dom';
import Dashboard from './pages/Dashboard';
import CardDetails from './pages/CardDetails';

export default function App() {
  return (
    <div className="app">
      <header className="app-header">
        <Link to="/" className="brand">
          CardHub
        </Link>
        <span className="tagline">Card servicing, without the phone call</span>
      </header>
      <main className="app-main">
        <Routes>
          <Route path="/" element={<Dashboard />} />
          <Route path="/cards/:id" element={<CardDetails />} />
        </Routes>
      </main>
      <footer className="app-footer">Demo project — not a real financial service.</footer>
    </div>
  );
}
