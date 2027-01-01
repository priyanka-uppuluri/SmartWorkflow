
import { BrowserRouter, Routes, Route } from "react-router-dom";

import Login from "./pages/Login";
import Register from "./pages/Register";
import Dashboard from "./pages/Dashboard";
import Projects from "./pages/Projects";
import Tasks from "./pages/Tasks";
import SmartPriority from "./pages/SmartPriority";
import Analytics from "./pages/Analytics";
import Dependencies from "./pages/Dependencies";
import WorkflowAutomation from "./pages/WorkflowAutomation";
import ProjectMembers from "./pages/ProjectMembers";
import WorkflowRules from "./pages/WorkflowRules";
function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route path="/dashboard" element={<Dashboard />} />
        <Route path="/projects" element={<Projects />} />
        <Route path="/tasks" element={<Tasks />} />
        <Route path="/analytics" element={<Analytics />} />
        <Route
  path="/projects/:projectId/dependencies"
  element={<Dependencies />}
/> 
<Route path="/workflow-rules" element={<WorkflowRules />} />
       <Route
  path="/projects/:projectId/members"
  element={<ProjectMembers />}
/>
        <Route path="/workflow-automation" element={<WorkflowAutomation />} />
        <Route
          path="/smart-priority/:projectId"
          element={<SmartPriority />}
        />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
