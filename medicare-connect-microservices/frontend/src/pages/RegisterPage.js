import React, { useState } from "react";
import { Alert, Button, Card, Form } from "react-bootstrap";
import { useNavigate, Link } from "react-router-dom";
import API from "../api/client";
import { useAuth } from "../store/AuthContext";

export default function RegisterPage() {
  const [form, setForm] = useState({
    fullName: "",
    email: "",
    password: "",
    phoneNumber: "",
    role: "PATIENT"
  });
  const [error, setError] = useState("");
  const { login } = useAuth();
  const navigate = useNavigate();

  const onSubmit = async (e) => {
    e.preventDefault();
    setError("");
    try {
      const { data } = await API.post("/auth/register", form);
      login(data);
      navigate(data.role === "DOCTOR" ? "/doctor" : "/patient");
    } catch (err) {
      setError(err?.response?.data?.message || "Registration failed");
    }
  };

  return (
      <div style={{ minHeight: "calc(100vh - 62px)", display: "flex", alignItems: "center", justifyContent: "center", padding: "40px 16px" }}>
        <Card className="auth-card shadow">
          <Card.Body>
            <div className="text-center mb-2">
              <span style={{ fontSize: "2rem" }}>📋</span>
            </div>
            <h3>Create Account</h3>
            <p className="text-center text-muted mb-4" style={{ fontSize: "0.9rem" }}>Join Medicare Connect today</p>
            {error && <Alert variant="danger">{error}</Alert>}
            <Form onSubmit={onSubmit}>
              <Form.Group className="mb-3">
                <Form.Label>Full Name</Form.Label>
                <Form.Control
                    placeholder="Enter your full name"
                    value={form.fullName}
                    onChange={(e) => setForm({ ...form, fullName: e.target.value })}
                />
              </Form.Group>
              <Form.Group className="mb-3">
                <Form.Label>Email</Form.Label>
                <Form.Control
                    type="email"
                    placeholder="Enter your email"
                    value={form.email}
                    onChange={(e) => setForm({ ...form, email: e.target.value })}
                />
              </Form.Group>
              <Form.Group className="mb-3">
                <Form.Label>Password</Form.Label>
                <Form.Control
                    type="password"
                    placeholder="Create a password"
                    value={form.password}
                    onChange={(e) => setForm({ ...form, password: e.target.value })}
                />
              </Form.Group>
              <Form.Group className="mb-3">
                <Form.Label>Phone Number</Form.Label>
                <Form.Control
                    placeholder="Enter your phone number"
                    value={form.phoneNumber}
                    onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })}
                />
              </Form.Group>
              <Form.Group className="mb-4">
                <Form.Label>Register As</Form.Label>
                <Form.Select value={form.role} onChange={(e) => setForm({ ...form, role: e.target.value })}>
                  <option value="PATIENT">Patient</option>
                  <option value="DOCTOR">Doctor</option>
                </Form.Select>
              </Form.Group>
              <Button type="submit" className="w-100">Create Account</Button>
            </Form>
            <div className="mt-3 text-center" style={{ fontSize: "0.9rem" }}>
              Already have an account? <Link to="/login" style={{ color: "var(--primary)", fontWeight: 600 }}>Sign in</Link>
            </div>
          </Card.Body>
        </Card>
      </div>
  );
}