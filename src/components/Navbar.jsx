import React from 'react';
import { useNavigate } from 'react-router-dom';
import { logout } from '../services/authService';

const Navbar = ({ onToggle }) => {
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <header className="cc-navbar">
      <button className="cc-toggle" onClick={onToggle} aria-label="Toggle sidebar">☰</button>
      <div className="cc-search">CloudCost AI Dashboard</div>
      <div className="cc-actions">
        <button className="cc-ghost">🔔</button>
        <button className="cc-ghost">⚙️</button>
        <button className="cc-avatar" onClick={handleLogout}>Logout</button>
      </div>
    </header>
  );
};

export default Navbar;
