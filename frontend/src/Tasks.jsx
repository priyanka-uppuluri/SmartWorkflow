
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
  User
} from "lucide-react";

import api from "../services/api";
import "./Tasks.css";

function Tasks() {
  const navigate = useNavigate();

  const [projects, setProjects] = useState([]);
  const [selectedProject, setSelectedProject] = useState("");
  const [tasks, setTasks] = useState([]);
  const [users, setUsers] = useState([]);

  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [priority, setPriority] = useState("MEDIUM");
  const [dueDate, setDueDate] = useState("");
  const [assignedUserId, setAssignedUserId] = useState("");

  const [editingId, setEditingId] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  // Check login and load projects and users
  useEffect(() => {
    if (!localStorage.getItem("token")) {
      navigate("/");
      return;
    }

    fetchProjects();
    fetchUsers();
  }, []);

  // Load projects
  const fetchProjects = async () => {
    try {
      const response = await api.get("/projects");
      setProjects(response.data);

      if (response.data.length > 0) {
        setSelectedProject(String(response.data[0].id));
      }
    } catch (err) {
      handleAuthError(err);
      setError("Unable to load projects.");
    }
  };

  // Load registered users for task assignment
  const fetchUsers = async () => {
    try {
      const response = await api.get("/users");
      setUsers(response.data);
    } catch (err) {
      handleAuthError(err);
      setError("Unable to load users for task assignment.");
    }
  };

  // Load tasks belonging to selected project
  const fetchTasks = async (projectId) => {
    if (!projectId) {
      setTasks([]);
      return;
    }

    setLoading(true);

    try {
      const response = await api.get(
        `/tasks/project/${projectId}`
      );

      setTasks(response.data);
      setError("");
    } catch (err) {
      handleAuthError(err);
      setError("Unable to load tasks.");
    } finally {
      setLoading(false);
    }
  };

  // Refresh tasks whenever project changes
  useEffect(() => {
    if (selectedProject) {
      fetchTasks(selectedProject);
    } else {
      setTasks([]);
    }
  }, [selectedProject]);

  // Handle authentication errors
  const handleAuthError = (err) => {
    if (
      err.response?.status === 401 ||
      err.response?.status === 403
    ) {
      localStorage.removeItem("token");
      navigate("/");
    }
  };

  // Clear task form
  const resetForm = () => {
    setTitle("");
    setDescription("");
    setPriority("MEDIUM");
    setDueDate("");
    setAssignedUserId("");
    setEditingId(null);
  };

  // Create or update task
  const handleSubmit = async (event) => {
    event.preventDefault();
    setError("");

    const taskData = {
      title,
      description,
      priority,
      dueDate: dueDate || null,
      assignedUserId: assignedUserId
        ? Number(assignedUserId)
        : null
    };

    try {
      if (editingId) {
        await api.put(
          `/tasks/${editingId}`,
          taskData
        );
      } else {
        await api.post(
          `/tasks/project/${selectedProject}`,
          taskData
        );
      }

      resetForm();
      await fetchTasks(selectedProject);

    } catch (err) {
      handleAuthError(err);

      setError(
        typeof err.response?.data === "string"
          ? err.response.data
          : "Unable to save task. Please check the details."
      );
    }
  };

  // Load task details into form for editing
  const handleEdit = (task) => {
    setEditingId(task.id);
    setTitle(task.title || "");
    setDescription(task.description || "");
    setPriority(task.priority || "MEDIUM");
    setDueDate(task.dueDate || "");

    setAssignedUserId(
      task.assignedUser?.id
        ? String(task.assignedUser.id)
        : ""
    );

    window.scrollTo({
      top: 0,
      behavior: "smooth"
    });
  };

  // Delete task
  const handleDelete = async (id) => {
    if (
      !window.confirm(
        "Are you sure you want to delete this task?"
      )
    ) {
      return;
    }

    try {
      await api.delete(`/tasks/${id}`);
      await fetchTasks(selectedProject);
    } catch (err) {
      handleAuthError(err);
      setError("Unable to delete task.");
    }
  };

  // Update task status
  const handleStatusChange = async (taskId, newStatus) => {
    setError("");

    try {
      await api.patch(
        `/tasks/${taskId}/status`,
        {
          status: newStatus
        }
      );

      await fetchTasks(selectedProject);

    } catch (err) {
      handleAuthError(err);
      setError("Unable to update task status.");
    }
  };

  // Logout
  const handleLogout = () => {
    localStorage.removeItem("token");
    navigate("/");
  };

  return (
    <div className="tasks-container">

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

          <Link to="/tasks" className="active">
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

      {/* Main content */}
      <main className="tasks-main">

        <header className="tasks-header">
          <div>
            <h1>Tasks</h1>
            <p>
              Create, organize and manage your tasks.
            </p>
          </div>
        </header>

        {/* Project selection */}
        <section className="task-project-selector">

          <label>Select Project</label>

          <select
            value={selectedProject}
            onChange={(e) => {
              setSelectedProject(e.target.value);
              resetForm();
              setError("");
            }}
          >
            <option value="">
              Choose a project
            </option>

            {projects.map((project) => (
              <option
                key={project.id}
                value={project.id}
              >
                {project.name}
              </option>
            ))}

          </select>

        </section>

        {selectedProject && (
          <>

            {/* Create or edit task */}
            <section className="task-form-card">

              <h2>
                {editingId
                  ? "Edit Task"
                  : "Create New Task"}
              </h2>

              <form onSubmit={handleSubmit}>

                <label>Task Title</label>

                <input
                  type="text"
                  placeholder="Enter task title"
                  value={title}
                  onChange={(e) =>
                    setTitle(e.target.value)
                  }
                  required
                />

                <label>Description</label>

                <textarea
                  placeholder="Describe your task"
                  value={description}
                  onChange={(e) =>
                    setDescription(e.target.value)
                  }
                  rows="3"
                />

                <label>Priority</label>

                <select
                  value={priority}
                  onChange={(e) =>
                    setPriority(e.target.value)
                  }
                >
                  <option value="LOW">Low</option>
                  <option value="MEDIUM">Medium</option>
                  <option value="HIGH">High</option>
                </select>

                <label>Due Date</label>

                <input
                  type="date"
                  value={dueDate}
                  onChange={(e) =>
                    setDueDate(e.target.value)
                  }
                />

                {/* Task assignment */}
                <label>
                  <User size={16} />
                  {" "}Assign Task To
                </label>

                <select
                  value={assignedUserId}
                  onChange={(e) =>
                    setAssignedUserId(e.target.value)
                  }
                >
                  <option value="">
                    Unassigned
                  </option>

                  {users.map((user) => (
                    <option
                      key={user.id}
                      value={user.id}
                    >
                      {user.name} ({user.email})
                    </option>
                  ))}
                </select>

                {users.length === 0 && (
                  <p>
                    No registered users available.
                  </p>
                )}

                {error && (
                  <p className="task-error">
                    {error}
                  </p>
                )}

                <button
                  type="submit"
                  className="task-submit"
                >
                  <Plus size={18} />

                  {editingId
                    ? "Update Task"
                    : "Add Task"}
                </button>

                {editingId && (
                  <button
                    type="button"
                    className="task-cancel"
                    onClick={resetForm}
                  >
                    Cancel
                  </button>
                )}

              </form>

            </section>

            {/* Task list */}
            <section className="task-list-section">

              <h2>My Tasks</h2>

              {loading ? (

                <p>Loading tasks...</p>

              ) : tasks.length === 0 ? (

                <p>
                  No tasks yet. Create your first task!
                </p>

              ) : (

                <div className="task-grid">

                  {tasks.map((task) => (

                    <div
                      className="task-card"
                      key={task.id}
                    >

                      <div className="task-card-heading">

                        <CheckSquare size={24} />

                        <span
                          className={`priority-${(
                            task.priority || "MEDIUM"
                          ).toLowerCase()}`}
                        >
                          {task.priority || "MEDIUM"}
                        </span>

                      </div>

                      <h3>{task.title}</h3>

                      <p>
                        {task.description ||
                          "No description provided."}
                      </p>

                      {/* Task status */}
                      <div className="task-details">

                        <label>Task Status</label>

                        <select
                          value={task.status || "TODO"}
                          onChange={(e) =>
                            handleStatusChange(
                              task.id,
                              e.target.value
                            )
                          }
                          className="task-status-select"
                        >
                          <option value="TODO">
                            To Do
                          </option>

                          <option value="IN_PROGRESS">
                            In Progress
                          </option>

                          <option value="DONE">
                            Completed
                          </option>

                          <option value="OVERDUE">
                            Overdue
                          </option>

                        </select>

                        <span>
                          Due: {task.dueDate || "Not set"}
                        </span>

                      </div>

                      {/* Assigned user */}
                      <div className="task-assigned-user">
                        <User size={16} />

                        <span>
                          Assigned to:{" "}
                          {task.assignedUser?.name ||
                            "Unassigned"}
                        </span>
                      </div>

                      {/* Edit and delete */}
                      <div className="task-actions">

                        <button
                          onClick={() => handleEdit(task)}
                        >
                          <Pencil size={16} />
                          Edit
                        </button>

                        <button
                          className="delete-task"
                          onClick={() =>
                            handleDelete(task.id)
                          }
                        >
                          <Trash2 size={16} />
                          Delete
                        </button>

                      </div>

                    </div>

                  ))}

                </div>

              )}

            </section>

          </>
        )}

        {!selectedProject && projects.length === 0 && (
          <p>
            Create a project first before adding tasks.
          </p>
        )}

      </main>

    </div>
  );
}

export default Tasks;

