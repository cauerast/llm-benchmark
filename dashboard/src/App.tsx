import { NavLink, Route, Routes } from 'react-router-dom';
import BenchmarkDetailPage from './pages/BenchmarkDetailPage';
import BenchmarksPage from './pages/BenchmarksPage';
import TasksPage from './pages/TasksPage';

export default function App() {
  return (
    <>
      <header className="topbar">
        <h1>LLM Benchmark</h1>
        <nav>
          <NavLink to="/" end>
            Benchmarks
          </NavLink>
          <NavLink to="/tasks">Tasks</NavLink>
        </nav>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<BenchmarksPage />} />
          <Route path="/tasks" element={<TasksPage />} />
          <Route path="/benchmarks/:id" element={<BenchmarkDetailPage />} />
        </Routes>
      </main>
    </>
  );
}