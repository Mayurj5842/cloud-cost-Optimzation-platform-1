import React, { useEffect, useState } from 'react';
import { saveAwsConnection, disconnectAws, getAwsConnection } from '../services/awsService';
import '../styles/dashboard.css';

const AWSConnection = () => {
  const [form, setForm] = useState({
    accountAlias: '',
    awsAccountId: '',
    region: '',
    accessKeyId: '',
    secretAccessKey: ''
  });
  const [connection, setConnection] = useState(null);
  const [status, setStatus] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    const loadConnection = async () => {
      const saved = await getAwsConnection();
      setConnection(saved);
    };
    loadConnection();
  }, []);

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleConnect = async (e) => {
    e.preventDefault();
    setStatus('');
    setError('');

    if (!form.awsAccountId || !form.accountAlias || !form.region || !form.accessKeyId || !form.secretAccessKey) {
      setError('Please complete all AWS connection fields.');
      return;
    }

    try {
      const saved = await saveAwsConnection(form);
      setConnection({ ...saved, credentials: '*** encrypted ***' });
      setStatus('AWS connection saved successfully.');
      setForm({ accountAlias: '', awsAccountId: '', region: '', accessKeyId: '', secretAccessKey: '' });
    } catch (err) {
      setError('Unable to save connection.');
      console.error(err);
    }
  };

  const handleDisconnect = () => {
    disconnectAws();
    setConnection(null);
    setStatus('AWS connection disconnected.');
  };

  return (
    <div className="cc-content" style={{ padding: 24, maxWidth: 980, margin: '0 auto' }}>
      <div className="cc-card" style={{ marginBottom: 20 }}>
        <h2>AWS Account Connection</h2>
        <p className="muted">Connect your AWS account for cloud cost analysis and cloud resource monitoring.</p>
      </div>

      {connection ? (
        <div className="cc-card" style={{ marginBottom: 20 }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 16 }}>
            <div>
              <h3>Connected AWS Account</h3>
              <p><strong>Alias:</strong> {connection.accountAlias}</p>
              <p><strong>Account ID:</strong> {connection.awsAccountId}</p>
              <p><strong>Region:</strong> {connection.region}</p>
            </div>
            <button className="btn btn-outline-danger" onClick={handleDisconnect}>Disconnect</button>
          </div>
          <div style={{ marginTop: 12, color: '#6b7280' }}>
            Your AWS credentials are stored securely in the browser mock storage and encrypted locally.
          </div>
        </div>
      ) : (
        <div className="cc-card" style={{ marginBottom: 20 }}>
          <h3>No AWS Account Connected</h3>
          <p className="muted">Use the form below to connect a mock AWS account.</p>
        </div>
      )}

      <div className="cc-card">
        <h3>Connect AWS Account</h3>
        <form onSubmit={handleConnect} style={{ display: 'grid', gap: 16, marginTop: 16 }}>
          <label>
            Account Alias
            <input type="text" name="accountAlias" value={form.accountAlias} onChange={handleChange} className="form-control" placeholder="e.g. Production-Account" />
          </label>
          <label>
            AWS Account ID
            <input type="text" name="awsAccountId" value={form.awsAccountId} onChange={handleChange} className="form-control" placeholder="123456789012" />
          </label>
          <label>
            AWS Region
            <input type="text" name="region" value={form.region} onChange={handleChange} className="form-control" placeholder="us-east-1" />
          </label>
          <label>
            Access Key ID
            <input type="text" name="accessKeyId" value={form.accessKeyId} onChange={handleChange} className="form-control" placeholder="AKIA..." />
          </label>
          <label>
            Secret Access Key
            <input type="password" name="secretAccessKey" value={form.secretAccessKey} onChange={handleChange} className="form-control" placeholder="secret key" />
          </label>
          <button type="submit" className="btn btn-primary">Connect AWS</button>
        </form>
        {status && <div className="mt-3" style={{ color: '#0f766e' }}>{status}</div>}
        {error && <div className="mt-3 text-danger">{error}</div>}
      </div>
    </div>
  );
};

export default AWSConnection;
