
import React, { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import api from "../services/api";

function ProjectMembers() {
    const { projectId } = useParams();

    const [members, setMembers] = useState([]);
    const [email, setEmail] = useState("");
    const [message, setMessage] = useState("");
    const [loading, setLoading] = useState(true);

    const fetchMembers = async () => {
        try {
            const response = await api.get(
                `/projects/${projectId}/members`
            );
            setMembers(response.data);
        } catch (error) {
            console.error(error);
            setMessage("Unable to load project members.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchMembers();
    }, [projectId]);

    const addMember = async (e) => {
        e.preventDefault();
        setMessage("");

        try {
            await api.post(
                `/projects/${projectId}/members`,
                {
                    email,
                    role: "MEMBER"
                }
            );

            setEmail("");
            setMessage("Project member added successfully!");
            await fetchMembers();
        } catch (error) {
            setMessage(
                typeof error.response?.data === "string"
                    ? error.response.data
                    : "Unable to add project member."
            );
        }
    };

    const removeMember = async (userId) => {
        try {
            await api.delete(
                `/projects/${projectId}/members/${userId}`
            );

            setMessage("Project member removed successfully!");
            await fetchMembers();
        } catch (error) {
            setMessage("Unable to remove project member.");
        }
    };

    if (loading) {
        return <h2>Loading project members...</h2>;
    }

    return (
        <div style={{ padding: "30px" }}>
            <h1>Project Team Management</h1>
            <p>Add and manage your project team members.</p>

            <form onSubmit={addMember}>
                <h2>Add Team Member</h2>

                <input
                    type="email"
                    placeholder="Enter registered user email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    required
                />

                <button type="submit">
                    Add Member
                </button>
            </form>

            {message && <p>{message}</p>}

            <h2>Project Members</h2>

            {members.length === 0 ? (
                <p>No team members added yet.</p>
            ) : (
                members.map((member) => (
                    <div
                        key={member.id}
                        style={{
                            padding: "15px",
                            marginBottom: "10px",
                            background: "#f1f5f9",
                            borderRadius: "8px"
                        }}
                    >
                        <h3>{member.email}</h3>
                        <p>Role: {member.role}</p>

                        <button
                            onClick={() =>
                                removeMember(member.userId)
                            }
                        >
                            Remove Member
                        </button>
                    </div>
                ))
            )}
        </div>
    );
}

export default ProjectMembers;
