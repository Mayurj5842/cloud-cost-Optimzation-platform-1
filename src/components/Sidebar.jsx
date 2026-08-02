import React from 'react';
import { NavLink } from 'react-router-dom';

const Sidebar = ({ collapsed }) => {
  return (
    <aside className={`cc-sidebar ${collapsed ? 'collapsed' : ''}`}>
      <div className="cc-brand">CloudCostAI</div>
      <nav className="cc-nav">
        <NavLink to="/dashboard" className={({isActive}) => isActive ? 'active' : ''}>Dashboard</NavLink>
        <NavLink to="/aws" className={({isActive}) => isActive ? 'active' : ''}>AWS Connection</NavLink>
        <NavLink to="/analytics" className={({isActive}) => isActive ? 'active' : ''}>Analytics</NavLink>
        <NavLink to="/reports" className={({isActive}) => isActive ? 'active' : ''}>Reports</NavLink>
        <NavLink to="/simulator" className={({isActive}) => isActive ? 'active' : ''}>Simulator</NavLink>
        <NavLink to="/profile" className={({isActive}) => isActive ? 'active' : ''}>Profile</NavLink>
      </nav>
      <div className="cc-footer">© {new Date().getFullYear()} SecureKloud</div>
    </aside>
  );
};

export default Sidebar;
