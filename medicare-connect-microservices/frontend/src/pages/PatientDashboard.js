import React, { useEffect, useState } from "react";
import { Alert, Button, Card, Col, Container, Form, Row, Table } from "react-bootstrap";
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

const formatDate = (dateStr) => {
  if (!dateStr) return "";
  const date = new Date(dateStr + "T00:00:00");
  return date.toLocaleDateString("en-US", {
    month: "short",
    day: "numeric",
    year: "numeric"
  });
};

export default function PatientDashboard() {
  const [doctors, setDoctors] = useState([]);
  const [slots, setSlots] = useState([]);
  const [appointments, setAppointments] = useState([]);
  const [records, setRecords] = useState([]);
  const [query, setQuery] = useState("");
  const [selectedDoctor, setSelectedDoctor] = useState(null);
  const [selectedSlot, setSelectedSlot] = useState("");
  const [notes, setNotes] = useState("");
  const [message, setMessage] = useState("");
  const [errorMessage, setErrorMessage] = useState("");
  const [isBooking, setIsBooking] = useState(false);
  const [expandedRecord, setExpandedRecord] = useState(null);

  const loadDoctors = async (search = "") => {
    const { data } = await API.get(`/doctors${search ? `?query=${search}` : ""}`);
    setDoctors(data);
  };

  const loadAppointments = async () => {
    const { data } = await API.get("/appointments/me");
    setAppointments(data);
  };

  const loadRecords = async () => {
    const { data } = await API.get("/medical-records");
    setRecords(data);
  };

  useEffect(() => {
    loadDoctors();
    loadAppointments();
    loadRecords();
  }, []);

  const loadSlots = async (doctorProfileId) => {
    const { data } = await API.get(`/doctors/${doctorProfileId}/slots`);
    setSlots(data);
  };

  const handleBook = async () => {
    try {
      setIsBooking(true);
      setMessage("");
      setErrorMessage("");

      await API.post("/appointments", { slotId: Number(selectedSlot), notes });
      setMessage("Appointment booked successfully.");
      setSelectedSlot("");
      setNotes("");
      loadAppointments();
      if (selectedDoctor) loadSlots(selectedDoctor.doctorProfileId);
    } catch (error) {
      console.error("Book appointment error:", error.response?.data || error.message);
      setErrorMessage(
          error.response?.data?.message ||
          `Failed to book appointment. Status: ${error.response?.status || "unknown"}`
      );
    } finally {
      setIsBooking(false);
    }
  };

  const handleCancel = async (id) => {
    try {
      setMessage("");
      setErrorMessage("");

      await API.put(`/appointments/${id}/cancel`);
      setMessage("Appointment cancelled.");
      loadAppointments();
      if (selectedDoctor) loadSlots(selectedDoctor.doctorProfileId);
    } catch (error) {
      console.error("Cancel appointment error:", error.response?.data || error.message);
      setErrorMessage(
          error.response?.data?.message ||
          `Failed to cancel appointment. Status: ${error.response?.status || "unknown"}`
      );
    }
  };

  return (
      <Container className="py-4">
        <h2 className="mb-3">Patient Dashboard</h2>
        {message && <Alert variant="success">{message}</Alert>}
        {errorMessage && <Alert variant="danger">{errorMessage}</Alert>}
        <Row>
          <Col lg={7}>
            <Card className="mb-4 shadow-sm">
              <Card.Body>
                <div className="d-flex gap-2 mb-3">
                  <Form.Control
                      placeholder="Search by specialization or department"
                      value={query}
                      onChange={(e) => setQuery(e.target.value)}
                  />
                  <Button onClick={() => loadDoctors(query)}>Search</Button>
                </div>
                <Table responsive bordered hover>
                  <thead>
                  <tr>
                    <th>Doctor</th>
                    <th>Specialization</th>
                    <th>Department</th>
                    <th></th>
                  </tr>
                  </thead>
                  <tbody>
                  {doctors.map((doctor) => (
                      <tr key={doctor.doctorProfileId}>
                        <td>{doctor.doctorName}</td>
                        <td>{doctor.specialization}</td>
                        <td>{doctor.department}</td>
                        <td>
                          <Button
                              size="sm"
                              onClick={() => {
                                setSelectedDoctor(doctor);
                                loadSlots(doctor.doctorProfileId);
                              }}
                          >
                            View Slots
                          </Button>
                        </td>
                      </tr>
                  ))}
                  </tbody>
                </Table>

                {selectedDoctor && (
                    <>
                      <h5 className="mt-4">Book with {selectedDoctor.doctorName}</h5>
                      <Form.Select className="mb-2" value={selectedSlot} onChange={(e) => setSelectedSlot(e.target.value)}>
                        <option value="">Select a slot</option>
                        {slots.map((slot) => (
                            <option value={slot.id} key={slot.id}>
                              {formatDateTime(slot.startTime)} to {formatDateTime(slot.endTime)}
                            </option>
                        ))}
                      </Form.Select>
                      <Form.Control
                          className="mb-2"
                          placeholder="Notes"
                          value={notes}
                          onChange={(e) => setNotes(e.target.value)}
                      />
                      <Button disabled={!selectedSlot || isBooking} onClick={handleBook}>
                        {isBooking ? "Booking..." : "Book Appointment"}
                      </Button>
                    </>
                )}
              </Card.Body>
            </Card>
          </Col>

          <Col lg={5}>
            <Card className="mb-4 shadow-sm">
              <Card.Body>
                <h5>My Appointments</h5>
                <Table responsive size="sm">
                  <thead>
                  <tr>
                    <th>Doctor</th>
                    <th>Time</th>
                    <th>Status</th>
                    <th></th>
                  </tr>
                  </thead>
                  <tbody>
                  {appointments.map((appointment) => (
                      <tr key={appointment.id}>
                        <td>{appointment.doctorName}</td>
                        <td>{formatDateTime(appointment.appointmentTime)}</td>
                        <td>{appointment.status}</td>
                        <td>
                          {(appointment.status === "BOOKED" || appointment.status === "RESCHEDULED") && (
                              <Button size="sm" variant="danger" onClick={() => handleCancel(appointment.id)}>
                                Cancel
                              </Button>
                          )}
                        </td>
                      </tr>
                  ))}
                  </tbody>
                </Table>
              </Card.Body>
            </Card>

            <Card className="shadow-sm">
              <Card.Body>
                <h5>My Medical Records</h5>
                <Table responsive size="sm">
                  <thead>
                  <tr>
                    <th>Visit Date</th>
                    <th>Doctor</th>
                    <th>Diagnosis</th>
                    <th></th>
                  </tr>
                  </thead>
                  <tbody>
                  {records.map((record) => (
                      <React.Fragment key={record.id}>
                        <tr>
                          <td>{formatDate(record.visitDate)}</td>
                          <td>{record.doctorName}</td>
                          <td>{record.diagnosis}</td>
                          <td>
                            <Button
                                size="sm"
                                variant="outline-info"
                                onClick={() => setExpandedRecord(expandedRecord === record.id ? null : record.id)}
                            >
                              {expandedRecord === record.id ? "Hide" : "Details"}
                            </Button>
                          </td>
                        </tr>
                        {expandedRecord === record.id && (
                            <tr>
                              <td colSpan={4}>
                                <Card className="border-info mt-1 mb-1">
                                  <Card.Body className="py-2">
                                    <Row>
                                      <Col sm={6} className="mb-2">
                                        <small className="text-muted d-block">Prescription</small>
                                        <span>{record.prescription || "N/A"}</span>
                                      </Col>
                                      <Col sm={6} className="mb-2">
                                        <small className="text-muted d-block">Record Created</small>
                                        <span>{record.createdAt ? formatDateTime(record.createdAt) : "N/A"}</span>
                                      </Col>
                                      <Col sm={12}>
                                        <small className="text-muted d-block">Consultation Notes</small>
                                        <span>{record.consultationNotes || "N/A"}</span>
                                      </Col>
                                    </Row>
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