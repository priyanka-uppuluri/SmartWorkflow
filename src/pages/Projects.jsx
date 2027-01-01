
import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";

import {
  LayoutDashboard,
  FolderKanban,
  CheckSquare,
  LogOut,
  Plus,
  Pencil,
  Trash2,
  Brain,
  Users
} from "lucide-react";

import api from "../services/api";
import "./Projects.css";

function Projects() {
  const navigate = useNavigate();

  const [projects, setProjects] = useState([]);
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [editingId, setEditingId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const fetchProjects = async () => {
    try {
      const response = await api.get("/projects");
      setProjects(response.data);
      setError("");
    } catch (err) {
      if (
        err.response?.status === 401 ||
        err.response?.status === 403
      ) {
        localStorage.removeItem("token");
        navigate("/");
        return;
      }

      setError("Unable to load projects.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (!localStorage.getItem("token")) {
      navigate("/");
      return;
    }

    fetchProjects();
  }, []);

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError("");

    const projectData = { name, description };

    try {
      if (editingId) {
        await api.put(`/projects/${editingId}`, projectData);
      } else {
        await api.post("/projects", projectData);
      }

      setName("");
      setDescription("");
      setEditingId(null);
      await fetchProjects();
    } catch (err) {
      setError(
        typeof err.response?.data === "string"
          ? err.response.data
          : "Unable to save project. Please check the details."
      );
    }
  };

  const handleEdit = (project) => {
    setEditingId(project.id);
    setName(project.name || "");
    setDescription(project.description || "");
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Are you sure you want to delete this project?")) {
      return;
    }

    try {
      await api.delete(`/projects/${id}`);
      await fetchProjects();
    } catch (err) {
      setError("Unable to delete project.");
    }
  };

  const handleLogout = () => {
    localStorage.removeItem("token");
    navigate("/");
  };

  return (
    <div className="projects-container">
      <aside className="sidebar">
        <h2>SmartWorkflow</h2>

        <nav>
          <Link to="/dashboard">
            <LayoutDashboard size={18} /> Dashboard
          </Link>

          <Link to="/projects" className="active">
            <FolderKanban size={18} /> Projects
          </Link>

          <Link to="/tasks">
            <CheckSquare size={18} /> Tasks
          </Link>

          <Link to="/analytics">
            <Brain size={18} /> Analytics
          </Link>

          <Link to="/workflow-automation">
            <Users size={18} /> Workflow Automation
          </Link>
        </nav>

        <button className="logout-button" onClick={handleLogout}>
          <LogOut size={18} /> Logout
        </button>
      </aside>

      <main className="projects-main">
        <header className="projects-header">
          <div>
            <h1>Projects</h1>
            <p>Organize and manage your projects.</p>
          </div>
        </header>

        <section className="project-form-card">
          <h2>{editingId ? "Edit Project" : "Create New Project"}</h2>

          <form onSubmit={handleSubmit}>
            <label>Project Name</label>

            <input
              type="text"
              placeholder="Enter project name"
              value={name}
              onChange={(e) => setName(e.target.value)}
              required
            />

            <label>Description</label>

            <textarea
              placeholder="Describe your project"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              rows="3"
            />

            {error && <p className="project-error">{error}</p>}

            <button type="submit" className="project-submit">
              <Plus size={18} />
              {editingId ? "Update Project" : "Add Project"}
            </button>

            {editingId && (
              <button
                type="button"
                onClick={() => {
                  setEditingId(null);
                  setName("");
                  setDescription("");
                }}
              >
                Cancel
              </button>
            )}
          </form>
        </section>

        <section className="project-list-section">
          <h2>My Projects</h2>

          {loading ? (
            <p>Loading projects...</p>
          ) : projects.length === 0 ? (
            <p>No projects yet. Create your first project!</p>
          ) : (
            <div className="project-grid">
              {projects.map((project) => (
                <div className="project-card" key={project.id}>
                  <FolderKanban size={28} />

                  <h3>{project.name}</h3>

                  <p>
                    {project.description || "No description provided."}
                  </p>

                  <div className="project-actions">
                    <button onClick={() => handleEdit(project)}>
                      <Pencil size={16} /> Edit
                    </button>

                    <button
                      className="delete-project"
                      onClick={() => handleDelete(project.id)}
                    >
                      <Trash2 size={16} /> Delete
                    </button>

                    <Link to={`/smart-priority/${project.id}`}>
                      <Brain size={16} /> Smart Priority
                    </Link>

                    <Link to={`/projects/${project.id}/dependencies`}>
                      <CheckSquare size={16} /> Task Dependencies
                    </Link>

                    <Link to={`/projects/${project.id}/members`}>
                      <Users size={16} /> Team Members
                    </Link>
                  </div>
                </div>
              ))}
            </div>
          )}
        </section>
      </main>
    </div>
  );
}

export default Projects;
