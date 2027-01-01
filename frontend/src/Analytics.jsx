
import React, { useEffect, useState } from "react";
import api from "../services/api";
import "./Analytics.css";

function Analytics() {
    const [analytics, setAnalytics] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {
        const fetchAnalytics = async () => {
            try {
                const response = await api.get("/analytics/dashboard");
                setAnalytics(response.data);
            } catch (err) {
                console.error("Analytics error:", err);
                setError("Unable to load analytics data.");
            } finally {
                setLoading(false);
            }
        };

        fetchAnalytics();
    }, []);

    if (loading) {
        return <p className="analytics-loading">Loading Analytics...</p>;
    }

    if (error) {
        return <p className="analytics-error">{error}</p>;
    }

    const cards = [
        { label: "Total Projects", value: analytics?.totalProjects ?? 0 },
        { label: "Total Tasks", value: analytics?.totalTasks ?? 0 },
        { label: "Completed Tasks", value: analytics?.completedTasks ?? 0 },
        { label: "Pending Tasks", value: analytics?.pendingTasks ?? 0 },
        { label: "Overdue Tasks", value: analytics?.overdueTasks ?? 0 },
        { label: "High Priority Tasks", value: analytics?.highPriorityTasks ?? 0 },
        { label: "Medium Priority Tasks", value: analytics?.mediumPriorityTasks ?? 0 },
        { label: "Low Priority Tasks", value: analytics?.lowPriorityTasks ?? 0 }
    ];

    return (
        <div className="analytics-container">
            <header className="analytics-header">
                <h1>Analytics Dashboard</h1>
                <p>Track your projects, tasks, and productivity.</p>
            </header>

            <section className="analytics-grid">
                {cards.map((card) => (
                    <div className="analytics-card" key={card.label}>
                        <h3>{card.label}</h3>
                        <h2>{card.value}</h2>
                    </div>
                ))}
            </section>
        </div>
    );
}

export default Analytics;
