import React from "react";
import { Container, Row, Col } from "react-bootstrap";
import { Link } from "react-router-dom";
import { useAuth } from "../store/AuthContext";

export default function HomePage() {
    const { user } = useAuth();

    return (
        <div className="page-wrapper">
            <div className="page-content">
                {/* Hero Section */}
                <section className="hero">
                    <Container>
                        <Row className="align-items-center">
                            <Col lg={7}>
                                <div className="hero-badge">Trusted Healthcare Platform</div>
                                <h1>
                                    Your Health, Our <span>Priority</span>
                                </h1>
                                <p className="hero-subtitle">
                                    Book appointments with top doctors, manage your medical records,
                                    and receive timely health reminders. All in one secure platform
                                    built for patients, doctors, and administrators.
                                </p>
                                <div>
                                    {!user ? (
                                        <>
                                            <Link to="/register" className="hero-btn hero-btn-primary">
                                                Get Started
                                            </Link>
                                            <Link to="/login" className="hero-btn hero-btn-outline">
                                                Sign In
                                            </Link>
                                        </>
                                    ) : (
                                        <Link
                                            to={user.role === "PATIENT" ? "/patient" : user.role === "DOCTOR" ? "/doctor" : "/admin"}
                                            className="hero-btn hero-btn-primary"
                                        >
                                            Go to Dashboard
                                        </Link>
                                    )}
                                </div>
                            </Col>
                        </Row>
                    </Container>
                </section>

                {/* Stats Bar */}
                <section className="stats-bar">
                    <Container>
                        <Row>
                            {[
                                ["7+", "Specialist Doctors"],
                                ["5+", "Departments"],
                                ["24/7", "Online Booking"],
                                ["100%", "Secure Records"]
                            ].map(([value, label], i) => (
                                <Col xs={6} md={3} key={i} className="stat-item py-2">
                                    <h3>{value}</h3>
                                    <p>{label}</p>
                                </Col>
                            ))}
                        </Row>
                    </Container>
                </section>

                {/* Features Section */}
                <section className="features-section">
                    <Container>
                        <div className="text-center">
                            <div className="section-label">What We Offer</div>
                            <h2 className="section-title">Everything You Need in One Place</h2>
                        </div>
                        <Row>
                            {[
                                {
                                    icon: "🔐",
                                    iconClass: "feature-icon-blue",
                                    title: "Secure Role-Based Access",
                                    desc: "Separate dashboards for patients, doctors, and administrators with JWT-secured authentication."
                                },
                                {
                                    icon: "🩺",
                                    iconClass: "feature-icon-green",
                                    title: "Doctor Discovery",
                                    desc: "Search doctors by specialization or department and view their profiles, qualifications, and availability."
                                },
                                {
                                    icon: "📅",
                                    iconClass: "feature-icon-amber",
                                    title: "Easy Appointment Booking",
                                    desc: "Browse available time slots, book appointments instantly, and receive confirmation via email."
                                },
                                {
                                    icon: "📋",
                                    iconClass: "feature-icon-rose",
                                    title: "Medical Records",
                                    desc: "Doctors can add detailed records after consultations. Patients can view their complete medical history."
                                },
                                {
                                    icon: "📧",
                                    iconClass: "feature-icon-purple",
                                    title: "Email Notifications",
                                    desc: "Get booking confirmations, appointment reminders, and alerts when new medical records are added."
                                },
                                {
                                    icon: "📊",
                                    iconClass: "feature-icon-blue",
                                    title: "Admin Dashboard",
                                    desc: "Comprehensive overview of platform activity including patient, doctor, and appointment statistics."
                                }
                            ].map((feature, i) => (
                                <Col md={6} lg={4} className="mb-4" key={i}>
                                    <div className="feature-card">
                                        <div className={`feature-icon ${feature.iconClass}`}>{feature.icon}</div>
                                        <h6>{feature.title}</h6>
                                        <p>{feature.desc}</p>
                                    </div>
                                </Col>
                            ))}
                        </Row>
                    </Container>
                </section>

                {/* How It Works */}
                <section style={{ padding: "60px 0", background: "var(--gray-100)" }}>
                    <Container>
                        <div className="text-center">
                            <div className="section-label">How It Works</div>
                            <h2 className="section-title">Simple Steps to Better Healthcare</h2>
                        </div>
                        <Row className="justify-content-center">
                            {[
                                { step: "1", title: "Create Account", desc: "Register as a patient or doctor in just a few clicks." },
                                { step: "2", title: "Find a Doctor", desc: "Search by specialization and browse available time slots." },
                                { step: "3", title: "Book & Visit", desc: "Confirm your appointment and get email reminders before your visit." },
                                { step: "4", title: "Get Your Records", desc: "After your visit, view diagnosis, prescription, and notes online." }
                            ].map((item, i) => (
                                <Col md={6} lg={3} className="mb-4 text-center" key={i}>
                                    <div
                                        style={{
                                            width: 56,
                                            height: 56,
                                            borderRadius: "50%",
                                            background: "var(--primary)",
                                            color: "var(--white)",
                                            display: "inline-flex",
                                            alignItems: "center",
                                            justifyContent: "center",
                                            fontSize: "1.3rem",
                                            fontWeight: 700,
                                            marginBottom: 16
                                        }}
                                    >
                                        {item.step}
                                    </div>
                                    <h6 style={{ fontWeight: 700, marginBottom: 8 }}>{item.title}</h6>
                                    <p style={{ fontSize: "0.88rem", color: "var(--gray-500)" }}>{item.desc}</p>
                                </Col>
                            ))}
                        </Row>
                    </Container>
                </section>
            </div>

            {/* Footer */}
            <footer className="mc-footer">
                <Container>
                    <Row>
                        <Col md={4} className="mb-4">
                            <div className="footer-brand">
                                Medi<span style={{ color: "var(--accent)" }}>Care</span> Connect
                            </div>
                            <p className="mt-2">
                                A modern hospital appointment and patient management system. Connecting
                                patients with the right doctors at the right time.
                            </p>
                        </Col>
                        <Col md={2} className="mb-4">
                            <h6>Platform</h6>
                            <p>
                                <Link to="/register">Register</Link><br />
                                <Link to="/login">Sign In</Link><br />
                                <span>Departments</span><br />
                                <span>Doctors</span>
                            </p>
                        </Col>
                        <Col md={3} className="mb-4">
                            <h6>Departments</h6>
                            <p>
                                Cardiology<br />
                                Dermatology<br />
                                Orthopedics<br />
                                Neurology<br />
                                Pediatrics
                            </p>
                        </Col>
                        <Col md={3} className="mb-4">
                            <h6>Contact</h6>
                            <p>
                                medicarehealth2314@gmail.com<br />
                                +1 (800) 123-4567<br />
                                Medicare Connect HQ<br />
                                Healthcare Avenue, USA
                            </p>
                        </Col>
                    </Row>
                    <div className="footer-divider" />
                    <div className="footer-bottom text-center">
                        &copy; {new Date().getFullYear()} Medicare Connect. All rights reserved. Built with React & Spring Boot.
                    </div>
                </Container>
            </footer>
        </div>
    );
}