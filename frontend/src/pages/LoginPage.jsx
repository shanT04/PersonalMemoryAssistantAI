import React from 'react';
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import AuthForm from "../components/AuthForm";
import AuthShell from "../components/AuthShell";
import { useAuth } from "../context/AuthContext";

export default function LoginPage() {
  const navigate = useNavigate();
  const { login } = useAuth();
  const [form, setForm] = useState({ email: "", password: "" });
  const [error, setError] = useState("");

  const handleChange = (event) => {
    setForm((prev) => ({ ...prev, [event.target.name]: event.target.value }));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    try {
      setError("");
      await login(form);
      navigate("/dashboard");
    } catch (err) {
      setError(err.response?.data?.message || "Login failed");
    }
  };

  return (
    <AuthShell
      title="Welcome back"
      subtitle="Sign in to search your saved memories with AI-assisted recall."
      sideText="Designed like a personal second brain: secure notes, fast retrieval, and conversational recall on top of your own data."
    >
      {error && <p className="mb-4 rounded-2xl bg-orange-400/15 px-4 py-3 text-sm text-orange-100">{error}</p>}
      <AuthForm
        fields={[
          { name: "email", label: "Email", type: "email", value: form.email, placeholder: "name@example.com" },
          { name: "password", label: "Password", type: "password", value: form.password, placeholder: "••••••••" }
        ]}
        onChange={handleChange}
        onSubmit={handleSubmit}
        submitLabel="Login"
        footer={
          <p className="text-sm text-slate-400">
            New here? <Link className="text-cyan-200" to="/register">Create an account</Link>
          </p>
        }
      />
    </AuthShell>
  );
}
