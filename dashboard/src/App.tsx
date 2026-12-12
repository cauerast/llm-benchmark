import { NavLink, Route, Routes } from 'react-router-dom';
import { DEMO_MODE } from './api';
import { resetDemo } from './demo/demoApi';
import BenchmarkDetailPage from './pages/BenchmarkDetailPage';
import BenchmarksPage from './pages/BenchmarksPage';
import TasksPage from './pages/TasksPage';

function Mark() {
  return (
    <svg viewBox="0 0 32 32" width="28" height="28" aria-hidden="true">
      <rect x="3" y="6" width="22" height="4" rx="2" fill="#2B50D6" />
      <rect x="3" y="14" width="14" height="4" rx="2" fill="#0F8A7E" />
      <rect x="3" y="22" width="26" height="4" rx="2" fill="#C77A0A" />
    </svg>
  );
}

function restartDemo() {
  resetDemo();
  window.location.assign('/');
}

export default function App() {
  return (
    <div className="shell">
      <aside className="sidebar">
        <NavLink to="/" className="brand" end>
          <Mark />
          <span>LLM Benchmark</span>
        </NavLink>
        <nav aria-label="Main">
          <NavLink to="/" end>
            Benchmarks
          </NavLink>
          <NavLink to="/tasks">Tasks</NavLink>
        </nav>
        <div className="connection">
          {DEMO_MODE ? (
            <>
              <p>
                <strong>Demo data.</strong> Models are simulated in your browser, nothing is sent
                to a server.
              </p>
              <button type="button" className="quiet" onClick={restartDemo}>
                Reset demo data
              </button>
            </>
          ) : (
            <p>
              <strong>Connected</strong> to api-service and gateway-service.
            </p>
          )}
          <a href="https://github.com/cauerast/llm-benchmark" target="_blank" rel="noreferrer">
            Source on GitHub
          </a>
        </div>
      </aside>
      <main className="content">
        <Routes>
          <Route path="/" element={<BenchmarksPage />} />
          <Route path="/tasks" element={<TasksPage />} />
          <Route path="/benchmarks/:id" element={<BenchmarkDetailPage />} />
        </Routes>
      </main>
    </div>
  );
}
