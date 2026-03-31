import React, { useState } from "react";
import { Alert, Button, Card, Form } from "react-bootstrap";
import { useNavigate, Link } from "react-router-dom";
import API from "../api/client";
import { useAuth } from "../store/AuthContext";

export default function LoginPage() {
  const [form, setForm] = useState({ email: "", password: "" });
  const [error, setError] = useState("");
  const { login } = useAuth();
  const navigate = useNavigate();

  const onSubmit = async (e) => {
    e.preventDefault();
    setError("");
    try {
      const { data } = await API.post("/auth/login", form);
      login(data);
      navigate(data.role === "PATIENT" ? "/patient" : data.role === "DOCTOR" ? "/doctor" : "/admin");
    } catch (err) {
      setError(err?.response?.data?.message || "Login failed");
    }
  };

  return (
      <div style={{ minHeight: "calc(100vh - 62px)", display: "flex", alignItems: "center", justifyContent: "center", padding: "40px 16px" }}>
        <Card className="auth-card shadow">
          <Card.Body>
            <div className="text-center mb-2">
              <span style={{ fontSize: "2rem" }}>🏥</span>
            </div>
            <h3>Welcome Back</h3>
            <p className="text-center text-muted mb-4" style={{ fontSize: "0.9rem" }}>Sign in to your Medicare Connect account</p>
            {error && <Alert variant="danger">{error}</Alert>}
            <Form onSubmit={onSubmit}>
              <Form.Group className="mb-3">
                <Form.Label>Email</Form.Label>
                <Form.Control
                    type="email"
                    placeholder="Enter your email"
                    value={form.email}
                    onChange={(e) => setForm({ ...form, email: e.target.value })}
                />
              </Form.Group>
              <Form.Group className="mb-4">
                <Form.Label>Password</Form.Label>
                <Form.Control
                    type="password"
                    placeholder="Enter your password"
                    value={form.password}
                    onChange={(e) => setForm({ ...form, password: e.target.value })}
                />
              </Form.Group>
              <Button type="submit" className="w-100">Sign In</Button>
            </Form>
            <div className="mt-3 text-center" style={{ fontSize: "0.9rem" }}>
              Don't have an account? <Link to="/register" style={{ color: "var(--primary)", fontWeight: 600 }}>Register here</Link>
            </div>
          </Card.Body>
        </Card>
      </div>
  );
}