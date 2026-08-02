import React from 'react';
import '../styles/dashboard.css';

const Profile = () => {
  return (
    <div style={{ padding: 24 }}>
      <div style={{ maxWidth: 900, margin: '0 auto' }}>
        <div className="cc-card" style={{ padding: 20 }}>
          <h2>User Profile</h2>
          <div style={{ display: 'flex', gap: 20, marginTop: 12 }}>
            <div style={{ minWidth: 120 }}>
              <div style={{ width: 120, height: 120, borderRadius: 12, background: '#eee' }}>Avatar</div>
            </div>
            <div style={{ flex: 1 }}>
              <p><strong>Name:</strong> Demo User</p>
              <p><strong>Email:</strong> user@example.com</p>
              <p><strong>Role:</strong> Admin</p>
              <p className="muted">Manage your account settings and profile information here.</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Profile;
