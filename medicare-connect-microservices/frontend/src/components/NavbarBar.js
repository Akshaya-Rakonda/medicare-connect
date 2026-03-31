import React from "react";
import { Container, Nav, Navbar, Button } from "react-bootstrap";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../store/AuthContext";

const NavbarBar = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  return (
      <Navbar expand="lg" className="mc-navbar">
        <Container>
          <Navbar.Brand as={Link} to="/">
            Medi<span className="brand-accent">Care</span> Connect
          </Navbar.Brand>
          <Navbar.Toggle aria-controls="main-nav" />
          <Navbar.Collapse id="main-nav">
            <Nav className="me-auto">
              {!user && <Nav.Link as={Link} to="/login">Login</Nav.Link>}
              {!user && <Nav.Link as={Link} to="/register">Register</Nav.Link>}
              {user?.role === "PATIENT" && <Nav.Link as={Link} to="/patient">Dashboard</Nav.Link>}
              {user?.role === "DOCTOR" && <Nav.Link as={Link} to="/doctor">Dashboard</Nav.Link>}
              {user?.role === "ADMIN" && <Nav.Link as={Link} to="/admin">Dashboard</Nav.Link>}
            </Nav>
            {user && (
                <div className="d-flex align-items-center gap-3">
              <span style={{ color: "rgba(255,255,255,0.85)", fontSize: "0.9rem" }}>
                {user.fullName}
                <span className="user-role-badge">{user.role}</span>
              </span>
                  <Button
                      variant="outline-light"
                      size="sm"
                      className="btn-logout"
                      onClick={() => {
                        logout();
                        navigate("/login");
                      }}
                  >
                    Logout
                  </Button>
                </div>
            )}
          </Navbar.Collapse>
        </Container>
      </Navbar>
  );
};

export default NavbarBar;