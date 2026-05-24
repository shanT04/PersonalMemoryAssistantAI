import React from 'react';
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import AuthForm from "../components/AuthForm";
import AuthShell from "../components/AuthShell";
import { useAuth } from "../context/AuthContext";

export default function RegisterPage() {
  const navigate = useNavigate();
  const { register } = useAuth();
  const [form, setForm] = useState({ name: "", email: "", password: "" });
  const [error, setError] = useState("");

  const handleChange = (event) => {
    setForm((prev) => ({ ...prev, [event.target.name]: event.target.value }));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    try {
      setError("");
      await register(form);
      navigate("/dashboard");
    } catch (err) {
      setError(err.response?.data?.message || "Registration failed");
    }
  };

  return (
    <AuthShell
      title="Create your vault"
      subtitle="Set up a secure workspace for personal notes, tasks, memories, and AI recall."
      sideText="Store learning notes, personal milestones, meeting actions, or private reflections. Then retrieve them later in plain language."
    >
      {error && <p className="mb-4 rounded-2xl bg-orange-400/15 px-4 py-3 text-sm text-orange-100">{error}</p>}
      <AuthForm
        fields={[
          { name: "name", label: "Full name", type: "text", value: form.name, placeholder: "Shakthi" },
          { name: "email", label: "Email", type: "email", value: form.email, placeholder: "name@example.com" },
          { name: "password", label: "Password", type: "password", value: form.password, placeholder: "Minimum 8 characters" }
        ]}
        onChange={handleChange}
        onSubmit={handleSubmit}
        submitLabel="Create Account"
        footer={
          <p className="text-sm text-slate-400">
            Already registered? <Link className="text-cyan-200" to="/login">Sign in</Link>
          </p>
        }
      />
    </AuthShell>
  );
}
