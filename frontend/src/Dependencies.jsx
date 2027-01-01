
import React, { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import api from "../services/api";

function Dependencies() {
    const { projectId } = useParams();

    const [tasks, setTasks] = useState([]);
    const [dependencies, setDependencies] = useState({});
    const [taskId, setTaskId] = useState("");
    const [dependsOnTaskId, setDependsOnTaskId] = useState("");
    const [loading, setLoading] = useState(true);
    const [message, setMessage] = useState("");

    const fetchData = async () => {
        try {
            const response = await api.get(`/tasks/project/${projectId}`);
            const taskList = response.data;

            setTasks(taskList);

            const dependencyData = {};

            await Promise.all(
                taskList.map(async (task) => {
                    const result = await api.get(
                        `/task-dependencies/${task.id}`
                    );
                    dependencyData[task.id] = result.data;
                })
            );

            setDependencies(dependencyData);
        } catch (error) {
            console.error(error);
            setMessage("Unable to load task dependencies.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        if (projectId) {
            fetchData();
        } else {
            setLoading(false);
            setMessage("Project ID is missing.");
        }
    }, [projectId]);

    const addDependency = async (e) => {
        e.preventDefault();
        setMessage("");

        if (!taskId || !dependsOnTaskId || taskId === dependsOnTaskId) {
            setMessage("Please select two different tasks.");
            return;
        }

        try {
            await api.post(`/task-dependencies/${taskId}`, {
                dependsOnTaskId: Number(dependsOnTaskId)
            });

            setMessage("Dependency added successfully!");
            setTaskId("");
            setDependsOnTaskId("");
            await fetchData();
        } catch (error) {
            setMessage(
                typeof error.response?.data === "string"
                    ? error.response.data
                    : "Unable to add dependency."
            );
        }
    };

    const deleteDependency = async (task, prerequisite) => {
        try {
            await api.delete(
                `/task-dependencies/${task}/${prerequisite}`
            );

            setMessage("Dependency deleted successfully!");
            await fetchData();
        } catch (error) {
            setMessage("Unable to delete dependency.");
        }
    };

    if (loading) {
        return <h2>Loading dependencies...</h2>;
    }

    return (
        <div style={{ padding: "30px" }}>
            <h1>Task Dependencies</h1>
            <p>Manage relationships between your project tasks.</p>

            <form onSubmit={addDependency} style={{ marginTop: "25px" }}>
                <label>Select Task</label>
                <br />

                <select
                    value={taskId}
                    onChange={(e) => setTaskId(e.target.value)}
                    required
                >
                    <option value="">Choose a task</option>

                    {tasks.map(task => (
                        <option key={task.id} value={task.id}>
                            {task.title}
                        </option>
                    ))}
                </select>

                <br /><br />

                <label>Depends On</label>
                <br />

                <select
                    value={dependsOnTaskId}
                    onChange={(e) => setDependsOnTaskId(e.target.value)}
                    required
                >
                    <option value="">Choose prerequisite task</option>

                    {tasks
                        .filter(task => String(task.id) !== taskId)
                        .map(task => (
                            <option key={task.id} value={task.id}>
                                {task.title}
                            </option>
                        ))}
                </select>

                <br /><br />

                <button type="submit">Add Dependency</button>
            </form>

            {message && <p>{message}</p>}

            <h2 style={{ marginTop: "30px" }}>
                Existing Dependencies
            </h2>

            {tasks.map(task => {
                const prerequisiteIds = dependencies[task.id] || [];

                return (
                    <div
                        key={task.id}
                        style={{
                            padding: "15px",
                            marginBottom: "12px",
                            background: "#f1f5f9",
                            borderRadius: "8px"
                        }}
                    >
                        <h3>{task.title}</h3>

                        {prerequisiteIds.length > 0 ? (
                            prerequisiteIds.map(id => {
                                const prerequisite = tasks.find(
                                    item => item.id === id
                                );

                                return (
                                    <p key={id}>
                                        Depends on:{" "}
                                        {prerequisite?.title || `Task ${id}`}
                                        {" "}
                                        <button
                                            type="button"
                                            onClick={() =>
                                                deleteDependency(task.id, id)
                                            }
                                        >
                                            Remove
                                        </button>
                                    </p>
                                );
                            })
                        ) : (
                            <p>No dependencies.</p>
                        )}
                    </div>
                );
            })}
        </div>
    );
}

export default Dependencies;
