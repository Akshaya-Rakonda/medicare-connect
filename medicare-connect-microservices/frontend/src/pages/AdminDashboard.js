import React, { useEffect, useState } from "react";
import { Badge, Card, Col, Container, Row, Table, Nav } from "react-bootstrap";
import { PieChart, Pie, Cell, ResponsiveContainer, Tooltip, Legend } from "recharts";
import API from "../api/client";

const formatDateTime = (dateTimeStr) => {
    if (!dateTimeStr) return "";
    const date = new Date(dateTimeStr);
    return date.toLocaleString("en-US", {
        month: "short",
        day: "numeric",
        year: "numeric",
        hour: "numeric",
        minute: "2-digit",
        hour12: true
    });
};

const statusBadge = (status) => {
    const variants = { BOOKED: "primary", COMPLETED: "success", CANCELLED: "secondary", RESCHEDULED: "warning" };
    return <Badge bg={variants[status] || "light"}>{status}</Badge>;
};

const PIE_COLORS = ["#1a6fc4", "#22b573", "#dc3545"];

export default function AdminDashboard() {
    const [stats, setStats] = useState(null);
    const [doctors, setDoctors] = useState([]);
    const [patients, setPatients] = useState([]);
    const [appointments, setAppointments] = useState([]);
    const [activeTab, setActiveTab] = useState("overview");

    useEffect(() => {
        API.get("/admin/dashboard").then(({ data }) => setStats(data));
        API.get("/admin/doctors").then(({ data }) => setDoctors(data)).catch(() => {});
        API.get("/admin/patients").then(({ data }) => setPatients(data)).catch(() => {});
        API.get("/admin/appointments").then(({ data }) => setAppointments(data)).catch(() => {});
    }, []);

    if (!stats) {
        return <Container className="py-4">Loading admin dashboard...</Container>;
    }

    const pieData = [
        { name: "Booked", value: stats.bookedAppointments },
        { name: "Completed", value: stats.completedAppointments },
        { name: "Cancelled", value: stats.cancelledAppointments }
    ].filter(d => d.value > 0);

    const completionRate = stats.totalAppointments > 0
        ? ((stats.completedAppointments / stats.totalAppointments) * 100).toFixed(1)
        : "0.0";

    const cancellationRate = stats.totalAppointments > 0
        ? ((stats.cancelledAppointments / stats.totalAppointments) * 100).toFixed(1)
        : "0.0";

    const statCards = [
        { label: "Total Patients", value: stats.totalPatients, accent: "stat-accent-blue" },
        { label: "Total Doctors", value: stats.totalDoctors, accent: "stat-accent-green" },
        { label: "Total Appointments", value: stats.totalAppointments, accent: "stat-accent-blue" },
        { label: "Booked", value: stats.bookedAppointments, accent: "stat-accent-green" },
        { label: "Cancelled", value: stats.cancelledAppointments, accent: "stat-accent-rose" },
        { label: "Completed", value: stats.completedAppointments, accent: "stat-accent-amber" }
    ];

    return (
        <Container className="py-4">
            <div className="dashboard-header">
                <h2>Admin Dashboard</h2>
                <p style={{ color: "var(--gray-500)", fontSize: "0.93rem" }}>
                    Overview of platform activity and statistics
                </p>
            </div>

            {/* Navigation Tabs */}
            <Nav variant="tabs" className="mb-4" activeKey={activeTab} onSelect={(k) => setActiveTab(k)}>
                <Nav.Item>
                    <Nav.Link eventKey="overview">Overview</Nav.Link>
                </Nav.Item>
                <Nav.Item>
                    <Nav.Link eventKey="doctors">Doctors ({doctors.length})</Nav.Link>
                </Nav.Item>
                <Nav.Item>
                    <Nav.Link eventKey="patients">Patients ({patients.length})</Nav.Link>
                </Nav.Item>
                <Nav.Item>
                    <Nav.Link eventKey="appointments">Recent Appointments</Nav.Link>
                </Nav.Item>
            </Nav>

            {/* ===== OVERVIEW TAB ===== */}
            {activeTab === "overview" && (
                <>
                    {/* Stat Cards */}
                    <Row>
                        {statCards.map(({ label, value, accent }) => (
                            <Col md={4} className="mb-3" key={label}>
                                <Card className={`admin-stat-card shadow-sm ${accent}`}>
                                    <Card.Body>
                                        <h5>{label}</h5>
                                        <h2>{value}</h2>
                                    </Card.Body>
                                </Card>
                            </Col>
                        ))}
                    </Row>

                    {/* KPIs + Pie Chart Row */}
                    <Row className="mt-2">
                        {/* KPI Cards */}
                        <Col lg={4} className="mb-3">
                            <Card className="shadow-sm h-100">
                                <Card.Body>
                                    <h5 style={{ fontSize: "0.95rem", marginBottom: 20 }}>Key Performance Indicators</h5>

                                    <div style={{ marginBottom: 20 }}>
                                        <div className="d-flex justify-content-between mb-1">
                                            <span style={{ fontSize: "0.85rem", color: "var(--gray-500)" }}>Completion Rate</span>
                                            <span style={{ fontSize: "0.85rem", fontWeight: 700, color: "var(--accent)" }}>{completionRate}%</span>
                                        </div>
                                        <div style={{ background: "var(--gray-100)", borderRadius: 8, height: 8, overflow: "hidden" }}>
                                            <div style={{ width: `${completionRate}%`, background: "var(--accent)", height: "100%", borderRadius: 8, transition: "width 0.5s" }} />
                                        </div>
                                    </div>

                                    <div style={{ marginBottom: 20 }}>
                                        <div className="d-flex justify-content-between mb-1">
                                            <span style={{ fontSize: "0.85rem", color: "var(--gray-500)" }}>Cancellation Rate</span>
                                            <span style={{ fontSize: "0.85rem", fontWeight: 700, color: "#dc3545" }}>{cancellationRate}%</span>
                                        </div>
                                        <div style={{ background: "var(--gray-100)", borderRadius: 8, height: 8, overflow: "hidden" }}>
                                            <div style={{ width: `${cancellationRate}%`, background: "#dc3545", height: "100%", borderRadius: 8, transition: "width 0.5s" }} />
                                        </div>
                                    </div>

                                    <div style={{ marginBottom: 20 }}>
                                        <div className="d-flex justify-content-between mb-1">
                                            <span style={{ fontSize: "0.85rem", color: "var(--gray-500)" }}>Avg Appointments per Doctor</span>
                                            <span style={{ fontSize: "0.85rem", fontWeight: 700, color: "var(--primary)" }}>
                            {stats.totalDoctors > 0 ? (stats.totalAppointments / stats.totalDoctors).toFixed(1) : "0"}
                          </span>
                                        </div>
                                    </div>

                                    <div>
                                        <div className="d-flex justify-content-between mb-1">
                                            <span style={{ fontSize: "0.85rem", color: "var(--gray-500)" }}>Avg Appointments per Patient</span>
                                            <span style={{ fontSize: "0.85rem", fontWeight: 700, color: "var(--primary)" }}>
                            {stats.totalPatients > 0 ? (stats.totalAppointments / stats.totalPatients).toFixed(1) : "0"}
                          </span>
                                        </div>
                                    </div>
                                </Card.Body>
                            </Card>
                        </Col>

                        {/* Pie Chart */}
                        <Col lg={8} className="mb-3">
                            <Card className="shadow-sm h-100">
                                <Card.Body>
                                    <h5 style={{ fontSize: "0.95rem", marginBottom: 10 }}>Appointment Status Distribution</h5>
                                    {pieData.length > 0 ? (
                                        <ResponsiveContainer width="100%" height={280}>
                                            <PieChart>
                                                <Pie
                                                    data={pieData}
                                                    cx="50%"
                                                    cy="50%"
                                                    innerRadius={65}
                                                    outerRadius={110}
                                                    paddingAngle={3}
                                                    dataKey="value"
                                                    label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}
                                                    labelLine={true}
                                                >
                                                    {pieData.map((entry, index) => (
                                                        <Cell key={`cell-${index}`} fill={PIE_COLORS[index % PIE_COLORS.length]} />
                                                    ))}
                                                </Pie>
                                                <Tooltip formatter={(value) => [value, "Count"]} />
                                                <Legend />
                                            </PieChart>
                                        </ResponsiveContainer>
                                    ) : (
                                        <div className="text-center py-5" style={{ color: "var(--gray-500)" }}>No appointment data yet</div>
                                    )}
                                </Card.Body>
                            </Card>
                        </Col>
                    </Row>
                </>
            )}

            {/* ===== DOCTORS TAB ===== */}
            {activeTab === "doctors" && (
                <Card className="shadow-sm">
                    <Card.Body>
                        <h5>All Doctors</h5>
                        <Table responsive hover size="sm" className="mt-3">
                            <thead>
                            <tr>
                                <th>Name</th>
                                <th>Specialization</th>
                                <th>Department</th>
                                <th>Experience</th>
                                <th>Fee</th>
                                <th>Hospital</th>
                            </tr>
                            </thead>
                            <tbody>
                            {doctors.length === 0 ? (
                                <tr><td colSpan={6} className="text-center py-3" style={{ color: "var(--gray-500)" }}>No doctors found</td></tr>
                            ) : (
                                doctors.map((doc) => (
                                    <tr key={doc.doctorProfileId}>
                                        <td style={{ fontWeight: 600 }}>{doc.doctorName}</td>
                                        <td>{doc.specialization}</td>
                                        <td>{doc.department}</td>
                                        <td>{doc.experienceYears} yrs</td>
                                        <td>${doc.consultationFee}</td>
                                        <td>{doc.hospitalName}</td>
                                    </tr>
                                ))
                            )}
                            </tbody>
                        </Table>
                    </Card.Body>
                </Card>
            )}

            {/* ===== PATIENTS TAB ===== */}
            {activeTab === "patients" && (
                <Card className="shadow-sm">
                    <Card.Body>
                        <h5>All Patients</h5>
                        <Table responsive hover size="sm" className="mt-3">
                            <thead>
                            <tr>
                                <th>ID</th>
                                <th>Name</th>
                                <th>Email</th>
                                <th>Phone</th>
                                <th>Status</th>
                            </tr>
                            </thead>
                            <tbody>
                            {patients.length === 0 ? (
                                <tr><td colSpan={5} className="text-center py-3" style={{ color: "var(--gray-500)" }}>No patients found</td></tr>
                            ) : (
                                patients.map((p) => (
                                    <tr key={p.id}>
                                        <td>{p.id}</td>
                                        <td style={{ fontWeight: 600 }}>{p.fullName}</td>
                                        <td>{p.email}</td>
                                        <td>{p.phoneNumber}</td>
                                        <td>
                                            <Badge bg={p.enabled ? "success" : "secondary"}>
                                                {p.enabled ? "Active" : "Disabled"}
                                            </Badge>
                                        </td>
                                    </tr>
                                ))
                            )}
                            </tbody>
                        </Table>
                    </Card.Body>
                </Card>
            )}

            {/* ===== APPOINTMENTS TAB ===== */}
            {activeTab === "appointments" && (
                <Card className="shadow-sm">
                    <Card.Body>
                        <h5>Recent Appointments</h5>
                        <Table responsive hover size="sm" className="mt-3">
                            <thead>
                            <tr>
                                <th>ID</th>
                                <th>Patient</th>
                                <th>Doctor</th>
                                <th>Time</th>
                                <th>Status</th>
                            </tr>
                            </thead>
                            <tbody>
                            {appointments.length === 0 ? (
                                <tr><td colSpan={5} className="text-center py-3" style={{ color: "var(--gray-500)" }}>No appointments found</td></tr>
                            ) : (
                                appointments.map((apt) => (
                                    <tr key={apt.id}>
                                        <td>{apt.id}</td>
                                        <td style={{ fontWeight: 600 }}>{apt.patientName}</td>
                                        <td>{apt.doctorName}</td>
                                        <td>{formatDateTime(apt.appointmentTime)}</td>
                                        <td>{statusBadge(apt.status)}</td>
                                    </tr>
                                ))
                            )}
                            </tbody>
                        </Table>
                    </Card.Body>
                </Card>
            )}
        </Container>
    );
}