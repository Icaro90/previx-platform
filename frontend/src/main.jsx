import React from "react";
import { createRoot } from "react-dom/client";
import App from "./app/App.jsx";
import "./shared/ui/styles.css";
import "./shared/ui/table-viewport.css";

createRoot(document.getElementById("root")).render(<React.StrictMode><App /></React.StrictMode>);
