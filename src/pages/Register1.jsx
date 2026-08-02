import { useState } from "react";
import { Container, Row, Col, Card, Form, Button, Alert } from "react-bootstrap";
import { Link, useNavigate } from "react-router-dom";
import { registerUser } from "../services/authService";
import "../styles/auth.css";

function Register1() {
    const navigate = useNavigate();

    const [formData, setFormData] = useState({
        fullName: "",
        email: "",
        password: ""
    });

    const [message, setMessage] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    const handleChange = (e) => {
        setFormData({
            ...formData,
            [e.target.name]: e.target.value
        });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setMessage("");
        setError("");
        setLoading(true);

        try {
            const response = await registerUser(formData);
            const data = response.data;
            setMessage(typeof data === 'string' ? data : (data.message || 'Registered'));
            setTimeout(() => navigate('/'), 1500);
        } catch (err) {
            const serverMsg = err?.response?.data || err.message || "Registration Failed";
            setError(typeof serverMsg === 'string' ? serverMsg : JSON.stringify(serverMsg));
            console.error('Registration error:', err);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="auth-wrapper" style={{ backgroundImage: "url('/images/register-bg.jpg')", backgroundSize: 'cover', backgroundPosition: 'center' }}>
            <Container>
                <Row className="justify-content-center">
                    <Col lg={5} md={7}>
                        <Card className="auth-card">
                            <Card.Body className="card-body">
                                <div className="text-center mb-4">
                                    <h2 className="fw-bold text-primary">CloudCostAI</h2>
                                    <p className="text-muted">Create your account</p>
                                </div>

                                {message && <Alert variant="success">{message}</Alert>}
                                {error && <Alert variant="danger">{error}</Alert>}

                                <Form onSubmit={handleSubmit}>
                                    <Form.Group className="mb-3">
                                        <Form.Label>Full Name</Form.Label>
                                        <Form.Control
                                            type="text"
                                            placeholder="Enter Full Name"
                                            name="fullName"
                                            value={formData.fullName}
                                            onChange={handleChange}
                                            required
                                        />
                                    </Form.Group>

                                    <Form.Group className="mb-3">
                                        <Form.Label>Email</Form.Label>
                                        <Form.Control
                                            type="email"
                                            placeholder="Enter Email"
                                            name="email"
                                            value={formData.email}
                                            onChange={handleChange}
                                            required
                                        />
                                    </Form.Group>

                                    <Form.Group className="mb-4">
                                        <Form.Label>Password</Form.Label>
                                        <Form.Control
                                            type="password"
                                            placeholder="Enter Password"
                                            name="password"
                                            value={formData.password}
                                            onChange={handleChange}
                                            required
                                        />
                                    </Form.Group>

                                    <Button type="submit" className="w-100" size="lg" disabled={loading}>
                                        {loading ? 'Registering...' : 'Register'}
                                    </Button>
                                </Form>

                                <div className="text-center mt-4">
                                    Already have an account?
                                    <Link to="/" className="ms-2">
                                        Login
                                    </Link>
                                </div>
                            </Card.Body>
                        </Card>
                    </Col>
                </Row>
            </Container>
        </div>
    );
}

export default Register1;