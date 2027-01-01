
import React, { useEffect, useState } from "react";
import api from "../services/api";

function WorkflowRules() {
    const [rules, setRules] = useState([]);
    const [ruleName, setRuleName] = useState("");
    const [description, setDescription] = useState("");
    const [triggerType, setTriggerType] = useState("TASK_COMPLETED");
    const [actionType, setActionType] = useState("SEND_NOTIFICATION");
    const [actionValue, setActionValue] = useState("");
    const [message, setMessage] = useState("");
    const [loading, setLoading] = useState(true);

    // FETCH WORKFLOW RULES
    const fetchRules = async () => {
        try {
            const response = await api.get("/workflow-rules");
            setRules(response.data);
        } catch (error) {
            console.error("Error loading workflow rules:", error);
            setMessage("Unable to load workflow rules.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchRules();
    }, []);

    // CREATE WORKFLOW RULE
    const addRule = async (e) => {
        e.preventDefault();
        setMessage("");

        try {
            await api.post("/workflow-rules", {
                ruleName,
                description,
                triggerType,
                actionType,
                actionValue,
                active: true
            });

            setRuleName("");
            setDescription("");
            setTriggerType("TASK_COMPLETED");
            setActionType("SEND_NOTIFICATION");
            setActionValue("");

            setMessage("Workflow rule created successfully!");
            await fetchRules();

        } catch (error) {
            console.error("Error creating workflow rule:", error);
            setMessage("Unable to create workflow rule.");
        }
    };

    // DELETE WORKFLOW RULE
    const deleteRule = async (id) => {
        try {
            await api.delete(`/workflow-rules/${id}`);

            setMessage("Workflow rule deleted successfully!");
            await fetchRules();

        } catch (error) {
            console.error("Delete error:", error);
            setMessage("Unable to delete workflow rule.");
        }
    };

    // ACTIVATE OR DEACTIVATE RULE
    const toggleRule = async (id) => {
        try {
            await api.put(`/workflow-rules/${id}/toggle`);

            setMessage("Workflow rule status updated!");
            await fetchRules();

        } catch (error) {
            console.error("Toggle error:", error);
            setMessage("Unable to update workflow rule status.");
        }
    };

    if (loading) {
        return <h2>Loading workflow rules...</h2>;
    }

    return (
        <div style={{ padding: "30px" }}>

            <h1>Workflow Rules</h1>

            <p>
                Create and manage automatic project workflow rules.
            </p>

            {/* CREATE RULE FORM */}
            <form onSubmit={addRule}>

                <h2>Create New Rule</h2>

                <label>Rule Name</label>

                <br />

                <input
                    type="text"
                    value={ruleName}
                    onChange={(e) => setRuleName(e.target.value)}
                    placeholder="Enter rule name"
                    required
                />

                <br /><br />

                <label>Description</label>

                <br />

                <textarea
                    value={description}
                    onChange={(e) => setDescription(e.target.value)}
                    placeholder="Describe the rule"
                />

                <br /><br />

                {/* TRIGGER */}
                <label>Trigger</label>

                <br />

                <select
                    value={triggerType}
                    onChange={(e) => setTriggerType(e.target.value)}
                >
                    <option value="TASK_COMPLETED">
                        Task Completed
                    </option>

                    <option value="TASK_OVERDUE">
                        Task Overdue
                    </option>

                    <option value="PROJECT_CREATED">
                        Project Created
                    </option>

                    <option value="TASK_CREATED">
                        Task Created
                    </option>
                </select>

                <br /><br />

                {/* ACTION */}
                <label>Action</label>

                <br />

                <select
                    value={actionType}
                    onChange={(e) => {
                        setActionType(e.target.value);
                        setActionValue("");
                    }}
                >
                    <option value="SEND_NOTIFICATION">
                        Send Notification
                    </option>

                    <option value="UPDATE_STATUS">
                        Update Task Status
                    </option>

                    <option value="CHANGE_PRIORITY">
                        Change Task Priority
                    </option>
                </select>

                <br /><br />

                {/* STATUS VALUE */}
                {actionType === "UPDATE_STATUS" && (
                    <div>
                        <label>New Task Status</label>

                        <br />

                        <select
                            value={actionValue}
                            onChange={(e) =>
                                setActionValue(e.target.value)
                            }
                            required
                        >
                            <option value="">
                                Select Status
                            </option>

                            <option value="TODO">TODO</option>
                            <option value="IN_PROGRESS">
                                IN_PROGRESS
                            </option>
                            <option value="DONE">DONE</option>
                        </select>

                        <br /><br />
                    </div>
                )}

                {/* PRIORITY VALUE */}
                {actionType === "CHANGE_PRIORITY" && (
                    <div>
                        <label>New Task Priority</label>

                        <br />

                        <select
                            value={actionValue}
                            onChange={(e) =>
                                setActionValue(e.target.value)
                            }
                            required
                        >
                            <option value="">
                                Select Priority
                            </option>

                            <option value="LOW">LOW</option>
                            <option value="MEDIUM">MEDIUM</option>
                            <option value="HIGH">HIGH</option>
                        </select>

                        <br /><br />
                    </div>
                )}

                <button type="submit">
                    Create Rule
                </button>

            </form>

            {/* MESSAGE */}
            {message && (
                <p style={{ marginTop: "15px" }}>
                    {message}
                </p>
            )}

            <hr />

            {/* EXISTING RULES */}
            <h2>Existing Workflow Rules</h2>

            {rules.length === 0 ? (
                <p>No workflow rules created yet.</p>
            ) : (
                rules.map((rule) => (

                    <div
                        key={rule.id}
                        style={{
                            padding: "15px",
                            marginBottom: "12px",
                            background: "#f1f5f9",
                            borderRadius: "8px"
                        }}
                    >

                        <h3>{rule.ruleName}</h3>

                        <p>
                            {rule.description}
                        </p>

                        <p>
                            Trigger: {rule.triggerType}
                        </p>

                        <p>
                            Action: {rule.actionType}
                        </p>

                        {rule.actionValue && (
                            <p>
                                Action Value: {rule.actionValue}
                            </p>
                        )}

                        <p>
                            Status:{" "}
                            {rule.active ? "Active" : "Inactive"}
                        </p>

                        <button
                            onClick={() => toggleRule(rule.id)}
                        >
                            {rule.active
                                ? "Deactivate Rule"
                                : "Activate Rule"}
                        </button>

                        {" "}

                        <button
                            onClick={() => deleteRule(rule.id)}
                        >
                            Delete Rule
                        </button>

                    </div>

                ))
            )}

        </div>
    );
}

export default WorkflowRules;
