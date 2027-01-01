import { useEffect, useState } from "react";
import { Link, useParams, useNavigate } from "react-router-dom";
import {
  LayoutDashboard,
  FolderKanban,
  CheckSquare,
  LogOut,
  Brain,
  RefreshCw
} from "lucide-react";

import api from "../services/api";
import "./SmartPriority.css";

function SmartPriority() {
  const { projectId } = useParams();
  const navigate = useNavigate();

  const [tasks, setTasks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const fetchPriorities = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await api.get(
        `/smart-priority/project/${projectId}`
      );

      setTasks(response.data);
    } catch (err) {
      if (
        err.response?.status === 401 ||
        err.response?.status === 403
      ) {
        localStorage.removeItem("token");
        navigate("/");
        return;
      }

      setError("Unable to load smart priorities.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (!localStorage.getItem("token")) {
      navigate("/");
      return;
    }

    fetchPriorities();
  }, [projectId]);

  const getPriorityColor = (priority) => {
    switch (priority?.toUpperCase()) {
      case "HIGH":
        return "#dc2626";
      case "MEDIUM":
        return "#d97706";
      case "LOW":
        return "#16a34a";
      default:
        return "#64748b";
    }
  };

  const handleLogout = () => {
    localStorage.removeItem("token");
    navigate("/");
  };

  return (
    <div className="smart-priority-container">

      {/* Sidebar */}
      <aside className="sidebar">
        <h2>SmartWorkflow</h2>

        <nav>
          <Link to="/dashboard">
            <LayoutDashboard size={18} />
            Dashboard
          </Link>

          <Link to="/projects">
            <FolderKanban size={18} />
            Projects
          </Link>

          <Link to="/tasks">
            <CheckSquare size={18} />
            Tasks
          </Link>

          <Link
            to={`/smart-priority/${projectId}`}
            className="active"
          >
            <Brain size={18} />
            Smart Priority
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

      {/* Main Content */}
      <main className="smart-priority-main">

        <header>
          <h1>Smart Prioritization</h1>

          <p>
            View intelligent priority suggestions for your project tasks.
          </p>
        </header>

        <button
          className="refresh-button"
          onClick={fetchPriorities}
          disabled={loading}
        >
          <RefreshCw size={18} />
          Refresh Priorities
        </button>

        {loading && (
          <p>Loading priorities...</p>
        )}

        {error && (
          <p className="priority-error">{error}</p>
        )}

        {!loading && !error && tasks.length === 0 && (
          <p>No tasks found for this project.</p>
        )}

        {!loading && !error && tasks.length > 0 && (
          <section className="priority-grid">

            {tasks.map((task) => (
              <div
                className="priority-card"
                key={task.taskId}
              >
                <h3>{task.taskTitle}</h3>

                <p>
                  Current Priority:{" "}
                  <strong>
                    {task.originalPriority || "Not specified"}
                  </strong>
                </p>

                <p>
                  Suggested Priority:{" "}
                  <strong
                    style={{
                      color: getPriorityColor(
                        task.suggestedPriority
                      )
                    }}
                  >
                    {task.suggestedPriority || "Not available"}
                  </strong>
                </p>

              </div>
            ))}

          </section>
        )}

      </main>
    </div>
  );
}

export default SmartPriority;
