import React, { useEffect, useState } from "react";
import { Alert, Badge, Button, Card, Col, Container, Form, Row, Table } from "react-bootstrap";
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
    const variants = {
        BOOKED: "primary",
        COMPLETED: "success",
        CANCELLED: "secondary",
        RESCHEDULED: "warning"
    };
    return <Badge bg={variants[status] || "light"}>{status}</Badge>;
};

export default function DoctorDashboard() {
    const [profile, setProfile] = useState({
        specialization: "",
        department: "",
        experienceYears: "",
        qualification: "",
        bio: "",
        consultationFee: "",
        hospitalName: ""
    });
    const [profileExists, setProfileExists] = useState(false);
    const [isEditing, setIsEditing] = useState(false);
    const [slot, setSlot] = useState({ startTime: "", endTime: "" });
    const [appointments, setAppointments] = useState([]);
    const [message, setMessage] = useState("");
    const [errorMessage, setErrorMessage] = useState("");

    // Medical record inline form state
    const [recordFormAppointmentId, setRecordFormAppointmentId] = useState(null);
    const [recordForm, setRecordForm] = useState({
        diagnosis: "",
        prescription: "",
        consultationNotes: ""
    });
    const [isSavingRecord, setIsSavingRecord] = useState(false);
    const [recordedAppointments, setRecordedAppointments] = useState(new Set());

    const loadProfile = async () => {
        try {
            const { data } = await API.get("/doctors/me/profile");
            if (data) {
                setProfile({
                    specialization: data.specialization || "",
                    department: data.department || "",
                    experienceYears: data.experienceYears ?? "",
                    qualification: data.qualification || "",
                    bio: data.bio || "",
                    consultationFee: data.consultationFee ?? "",
                    hospitalName: data.hospitalName || ""
                });
                const hasData = data.specialization || data.department || data.qualification;
                setProfileExists(!!hasData);
                setIsEditing(false);
            }
        } catch (error) {
            if (error.response?.status === 404) {
                setProfileExists(false);
                setIsEditing(true);
            } else {
                console.error("Load profile error:", error.response?.data || error.message);
            }
        }
    };

    const loadAppointments = async () => {
        try {
            const { data } = await API.get("/appointments/me");
            setAppointments(data);
        } catch (error) {
            console.error("Load appointments error:", error.response?.data || error.message);
            setErrorMessage("Failed to load appointments.");
        }
    };

    const loadRecordedAppointments = async () => {
        try {
            const { data } = await API.get("/medical-records/recorded-appointments");
            if (data && Array.isArray(data)) {
                setRecordedAppointments(new Set(data));
            }
        } catch (error) {
            console.error("Load recorded appointments error:", error.response?.data || error.message);
        }
    };

    useEffect(() => {
        loadProfile();
        loadAppointments();
        loadRecordedAppointments();
    }, []);

    const saveProfile = async () => {
        try {
            setMessage("");
            setErrorMessage("");

            await API.put("/doctors/me/profile", {
                ...profile,
                experienceYears: Number(profile.experienceYears),
                consultationFee: Number(profile.consultationFee)
            });

            setMessage("Doctor profile updated successfully.");
            await loadProfile();
        } catch (error) {
            console.error("Save profile error:", error.response?.data || error.message);
            setErrorMessage(
                error.response?.data?.message ||
                `Failed to save profile. Status: ${error.response?.status || "unknown"}`
            );
        }
    };

    const handleCancelEdit = () => {
        setIsEditing(false);
        loadProfile();
    };

    const addSlot = async () => {
        try {
            setMessage("");
            setErrorMessage("");

            if (!slot.startTime || !slot.endTime) {
                setErrorMessage("Please select both start time and end time.");
                return;
            }

            const payload = {
                startTime: `${slot.startTime}:00`,
                endTime: `${slot.endTime}:00`
            };

            await API.post("/doctors/me/slots", payload);

            setMessage("Availability slot added.");
            setSlot({ startTime: "", endTime: "" });

        } catch (error) {
            console.error("Add slot error:", error.response?.data || error.message);
            setErrorMessage(
                error.response?.data?.message ||
                `Failed to add slot. Status: ${error.response?.status || "unknown"}`
            );
        }
    };

    const handleComplete = async (appointmentId) => {
        try {
            setMessage("");
            setErrorMessage("");
            await API.put(`/appointments/${appointmentId}/complete`);
            setMessage("Appointment marked as completed.");
            loadAppointments();
        } catch (error) {
            console.error("Complete error:", error.response?.data || error.message);
            setErrorMessage(
                error.response?.data?.message ||
                `Failed to complete appointment. Status: ${error.response?.status || "unknown"}`
            );
        }
    };

    const openRecordForm = (appointment) => {
        setRecordFormAppointmentId(appointment.id);
        setRecordForm({ diagnosis: "", prescription: "", consultationNotes: "" });
    };

    const cancelRecordForm = () => {
        setRecordFormAppointmentId(null);
        setRecordForm({ diagnosis: "", prescription: "", consultationNotes: "" });
    };

    const markAsRecorded = (appointmentId) => {
        setRecordedAppointments((prev) => new Set(prev).add(appointmentId));
    };

    const submitRecord = async (appointment) => {
        try {
            setIsSavingRecord(true);
            setMessage("");
            setErrorMessage("");

            const visitDate = appointment.appointmentTime
                ? appointment.appointmentTime.substring(0, 10)
                : new Date().toISOString().substring(0, 10);

            await API.post("/medical-records", {
                patientId: appointment.patientId,
                appointmentId: appointment.id,
                visitDate: visitDate,
                diagnosis: recordForm.diagnosis,
                prescription: recordForm.prescription,
                consultationNotes: recordForm.consultationNotes
            });

            setMessage("Medical record created successfully.");
            markAsRecorded(appointment.id);
            setRecordFormAppointmentId(null);
            setRecordForm({ diagnosis: "", prescription: "", consultationNotes: "" });
        } catch (error) {
            if (error.response?.status === 409) {
                markAsRecorded(appointment.id);
                setRecordFormAppointmentId(null);
                setRecordForm({ diagnosis: "", prescription: "", consultationNotes: "" });
                setMessage("A medical record already exists for this appointment.");
            } else {
                console.error("Create record error:", error.response?.data || error.message);
                setErrorMessage(
                    error.response?.data?.message ||
                    `Failed to create medical record. Status: ${error.response?.status || "unknown"}`
                );
            }
        } finally {
            setIsSavingRecord(false);
        }
    };

    const profileFieldLabels = {
        specialization: "Specialization",
        department: "Department",
        experienceYears: "Experience (Years)",
        qualification: "Qualification",
        bio: "Bio",
        consultationFee: "Consultation Fee",
        hospitalName: "Hospital Name"
    };

    const hasRecord = (appointmentId) => recordedAppointments.has(appointmentId);

    return (
        <Container className="py-4">
            <h2 className="mb-3">Doctor Dashboard</h2>

            {message && <Alert variant="success">{message}</Alert>}
            {errorMessage && <Alert variant="danger">{errorMessage}</Alert>}

            <Row>
                <Col lg={6}>
                    <Card className="mb-4 shadow-sm">
                        <Card.Body>
                            <div className="d-flex justify-content-between align-items-center mb-3">
                                <h5 className="mb-0">Doctor Profile</h5>
                                {profileExists && !isEditing && (
                                    <Button variant="outline-primary" size="sm" onClick={() => setIsEditing(true)}>
                                        Edit Profile
                                    </Button>
                                )}
                            </div>
                            <Row>
                                {Object.entries(profile).map(([key, value]) => (
                                    <Col md={key === "bio" ? 12 : 6} className="mb-2" key={key}>
                                        <Form.Label className="mb-1 small text-muted">
                                            {profileFieldLabels[key] || key}
                                        </Form.Label>
                                        {key === "bio" ? (
                                            <Form.Control
                                                as="textarea"
                                                rows={3}
                                                placeholder={profileFieldLabels[key]}
                                                value={value}
                                                disabled={profileExists && !isEditing}
                                                onChange={(e) => setProfile({ ...profile, [key]: e.target.value })}
                                            />
                                        ) : (
                                            <Form.Control
                                                type={key === "experienceYears" || key === "consultationFee" ? "number" : "text"}
                                                placeholder={profileFieldLabels[key]}
                                                value={value}
                                                disabled={profileExists && !isEditing}
                                                onChange={(e) => setProfile({ ...profile, [key]: e.target.value })}
                                            />
                                        )}
                                    </Col>
                                ))}
                            </Row>
                            <div className="mt-3 d-flex gap-2">
                                {(!profileExists || isEditing) && (
                                    <Button onClick={saveProfile}>
                                        {profileExists ? "Save Changes" : "Save Profile"}
                                    </Button>
                                )}
                                {profileExists && isEditing && (
                                    <Button variant="secondary" onClick={handleCancelEdit}>
                                        Cancel
                                    </Button>
                                )}
                            </div>
                        </Card.Body>
                    </Card>

                    <Card className="shadow-sm">
                        <Card.Body>
                            <h5>Add Availability Slot</h5>
                            <Form.Control
                                className="mb-2"
                                type="datetime-local"
                                value={slot.startTime}
                                onChange={(e) => setSlot({ ...slot, startTime: e.target.value })}
                            />
                            <Form.Control
                                className="mb-2"
                                type="datetime-local"
                                value={slot.endTime}
                                onChange={(e) => setSlot({ ...slot, endTime: e.target.value })}
                            />
                            <Button onClick={addSlot}>Add Slot</Button>
                        </Card.Body>
                    </Card>
                </Col>

                <Col lg={6}>
                    <Card className="mb-4 shadow-sm">
                        <Card.Body>
                            <h5>My Appointments</h5>
                            <Table responsive size="sm">
                                <thead>
                                <tr>
                                    <th>Patient</th>
                                    <th>Time</th>
                                    <th>Status</th>
                                    <th>Actions</th>
                                </tr>
                                </thead>
                                <tbody>
                                {appointments.map((appointment) => (
                                    <React.Fragment key={appointment.id}>
                                        <tr>
                                            <td>{appointment.patientName}</td>
                                            <td>{formatDateTime(appointment.appointmentTime)}</td>
                                            <td>{statusBadge(appointment.status)}</td>
                                            <td>
                                                <div className="d-flex gap-1 flex-wrap">
                                                    {(appointment.status === "BOOKED" || appointment.status === "RESCHEDULED") && (
                                                        <Button size="sm" variant="success" onClick={() => handleComplete(appointment.id)}>
                                                            Complete
                                                        </Button>
                                                    )}
                                                    {appointment.status === "COMPLETED"
                                                        && !hasRecord(appointment.id)
                                                        && recordFormAppointmentId !== appointment.id && (
                                                            <Button size="sm" variant="outline-primary" onClick={() => openRecordForm(appointment)}>
                                                                Add Record
                                                            </Button>
                                                        )}
                                                    {appointment.status === "COMPLETED"
                                                        && hasRecord(appointment.id) && (
                                                            <Badge bg="info">Record Added</Badge>
                                                        )}
                                                </div>
                                            </td>
                                        </tr>
                                        {recordFormAppointmentId === appointment.id && (
                                            <tr>
                                                <td colSpan={4}>
                                                    <Card className="border-primary mt-1 mb-1">
                                                        <Card.Body>
                                                            <h6>Medical Record for {appointment.patientName}</h6>
                                                            <Form.Control
                                                                className="mb-2"
                                                                placeholder="Diagnosis"
                                                                value={recordForm.diagnosis}
                                                                onChange={(e) => setRecordForm({ ...recordForm, diagnosis: e.target.value })}
                                                            />
                                                            <Form.Control
                                                                className="mb-2"
                                                                placeholder="Prescription"
                                                                value={recordForm.prescription}
                                                                onChange={(e) => setRecordForm({ ...recordForm, prescription: e.target.value })}
                                                            />
                                                            <Form.Control
                                                                className="mb-2"
                                                                as="textarea"
                                                                rows={3}
                                                                placeholder="Consultation Notes"
                                                                value={recordForm.consultationNotes}
                                                                onChange={(e) => setRecordForm({ ...recordForm, consultationNotes: e.target.value })}
                                                            />
                                                            <div className="d-flex gap-2">
                                                                <Button size="sm" disabled={isSavingRecord} onClick={() => submitRecord(appointment)}>
                                                                    {isSavingRecord ? "Saving..." : "Save Record"}
                                                                </Button>
                                                                <Button size="sm" variant="secondary" disabled={isSavingRecord} onClick={cancelRecordForm}>
                                                                    Cancel
                                                                </Button>
                                                            </div>
                                                        </Card.Body>
                                                    </Card>
                                                </td>
                                            </tr>
                                        )}
                                    </React.Fragment>
                                ))}
                                </tbody>
                            </Table>
                        </Card.Body>
                    </Card>
                </Col>
            </Row>
        </Container>
    );
}