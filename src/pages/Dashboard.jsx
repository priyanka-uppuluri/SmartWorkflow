
import { useEffect, useState } from "react";
import { useNavigate, Link } from "react-router-dom";

import {
  LayoutDashboard,
  FolderKanban,
  CheckSquare,
  Clock,
  AlertCircle,
  LogOut,
  TrendingUp,
  Flag,
  Settings
} from "lucide-react";

import api from "../services/api";
import "./Dashboard.css";

function Dashboard() {
  const [stats, setStats] = useState({
    totalProjects: 0,
    totalTasks: 0,
    completedTasks: 0,
    pendingTasks: 0,
    overdueTasks: 0,
    highPriorityTasks: 0,
    mediumPriorityTasks: 0,
    lowPriorityTasks: 0
  });

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const navigate = useNavigate();

  useEffect(() => {
    const token = localStorage.getItem("token");

    if (!token) {
      navigate("/");
      return;
    }

    const fetchAnalytics = async () => {
      try {
        const response = await api.get("/analytics/dashboard");
        setStats(response.data);
      } catch (err) {
        if (
          err.response?.status === 401 ||
          err.response?.status === 403
        ) {
          localStorage.removeItem("token");
          navigate("/");
          return;
        }

        setError("Unable to load dashboard statistics.");
      } finally {
        setLoading(false);
      }
    };

    fetchAnalytics();
  }, [navigate]);

  const handleLogout = () => {
    localStorage.removeItem("token");
    navigate("/");
  };

  return (
    <div className="dashboard-container">

      <aside className="sidebar">
        <h2>SmartWorkflow</h2>

        <nav>
          <Link className="active" to="/dashboard">
            <LayoutDashboard size={18} />
            Dashboard
          </Link>

          <Link to="/analytics">
            <TrendingUp size={18} />
            Analytics
          </Link>

          <Link to="/projects">
            <FolderKanban size={18} />
            Projects
          </Link>

          <Link to="/workflow-automation">
            <Settings size={18} />
            Workflow Automation
          </Link>

          <Link to="/tasks">
            <CheckSquare size={18} />
            Tasks
          </Link>
        </nav>

        <button
          className="logout-button"
          onClick={handleLogout}
        >
          <LogOut size={18} />
          Logout
        </button>
      </aside>

      <main className="dashboard-main">

        <header className="dashboard-header">
          <div>
            <h1>Dashboard</h1>
            <p>Welcome to your SmartWorkflow workspace!</p>
          </div>
        </header>

        {loading ? (
          <p>Loading dashboard statistics...</p>
        ) : error ? (
          <p style={{ color: "red" }}>{error}</p>
        ) : (
          <>
            <section className="stats-grid">

              <div className="stat-card">
                <FolderKanban />
                <h3>Total Projects</h3>
                <h2>{stats.totalProjects}</h2>
              </div>

              <div className="stat-card">
                <CheckSquare />
                <h3>Total Tasks</h3>
                <h2>{stats.totalTasks}</h2>
              </div>

              <div className="stat-card">
                <Clock />
                <h3>Pending Tasks</h3>
                <h2>{stats.pendingTasks}</h2>
              </div>

              <div className="stat-card">
                <AlertCircle />
                <h3>Overdue Tasks</h3>
                <h2>{stats.overdueTasks}</h2>
              </div>

              <div className="stat-card">
                <TrendingUp />
                <h3>Completed Tasks</h3>
                <h2>{stats.completedTasks}</h2>
              </div>

              <div className="stat-card">
                <Flag />
                <h3>High Priority Tasks</h3>
                <h2>{stats.highPriorityTasks}</h2>
              </div>

            </section>

            <section className="welcome-card">
              <h2>Your productivity starts here!</h2>

              <p>
                Organize projects, manage tasks, track deadlines,
                and improve your workflow.
              </p>

              <p>
                Medium Priority: {stats.mediumPriorityTasks}
              </p>

              <p>
                Low Priority: {stats.lowPriorityTasks}
              </p>
            </section>
          </>
        )}

      </main>
    </div>
  );
}

export default Dashboard;
