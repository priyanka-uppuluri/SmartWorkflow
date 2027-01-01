
import React, { useEffect, useState } from "react";
import api from "../services/api";

function WorkflowAutomation() {
    const [overdueCount, setOverdueCount] = useState(0);
    const [loading, setLoading] = useState(true);
    const [message, setMessage] = useState("");
    const [updating, setUpdating] = useState(false);

    const fetchOverdueCount = async () => {
        try {
            const response = await api.get("/workflow/overdue-count");
            setOverdueCount(response.data.overdueTaskCount);
        } catch (error) {
            console.error("Overdue count error:", error);
            setMessage("Unable to load overdue task count.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchOverdueCount();
    }, []);

    const handleUpdate = async () => {
        setUpdating(true);
        setMessage("");

        try {
            const response = await api.post("/workflow/update-overdue");
            setMessage(
                `${response.data.message}. Tasks updated: ${response.data.updatedTasks}`
            );
            await fetchOverdueCount();
        } catch (error) {
            console.error("Workflow automation error:", error);
            setMessage("Unable to execute workflow automation.");
        } finally {
            setUpdating(false);
        }
    };

    return (
        <div style={{ padding: "30px" }}>
            <h1>Workflow Automation</h1>
            <p>Automatically identify and update overdue tasks.</p>

            <div style={{
                marginTop: "25px",
                padding: "25px",
                background: "#f1f5f9",
                borderRadius: "10px",
                maxWidth: "400px"
            }}>
                <h2>Overdue Tasks</h2>
                <h1>{loading ? "Loading..." : overdueCount}</h1>
                <p>Tasks that have passed their due date.</p>

                <button
                    onClick={handleUpdate}
                    disabled={updating || loading}
                >
                    {updating ? "Updating..." : "Run Workflow Automation"}
                </button>

                {message && <p>{message}</p>}
            </div>
        </div>
    );
}

export default WorkflowAutomation;
