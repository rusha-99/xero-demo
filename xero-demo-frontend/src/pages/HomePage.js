import React, { useEffect, useState } from 'react'
import { getAuthUrl, getAuthStatus } from '../api/xeroApi'

const HomePage = () => {
  const [isAuthenticated, setIsAuthenticated] = useState(false)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    getAuthStatus()
      .then((res) => setIsAuthenticated(res.data.authenticated))
      .catch(() => setIsAuthenticated(false))
      .finally(() => setLoading(false))
  }, [])

  const handleConnectXero = async () => {
    try {
      const res = await getAuthUrl()
      window.location.href = res.data.url // Redirect to Xero login
    } catch (err) {
      alert('Failed to get Xero auth URL: ' + err.message)
    }
  }

  if (loading) return <p>Checking auth status...</p>

  return (
    <div
      style={{ maxWidth: '600px', margin: '60px auto', textAlign: 'center' }}
    >
      <h1 style={{ color: '#13B5EA' }}>Xero Integration Demo</h1>
      <p>Connect your Xero account to view contacts, invoices, and accounts.</p>

      {isAuthenticated ? (
        <div>
          <p style={{ color: 'green', fontWeight: 'bold' }}>
            ✅ Connected to Xero!
          </p>
          <a href="/dashboard">
            <button style={btnStyle}>Go to Dashboard →</button>
          </a>
        </div>
      ) : (
        <button onClick={handleConnectXero} style={btnStyle}>
          Connect to Xero
        </button>
      )}
    </div>
  )
}

const btnStyle = {
  background: '#13B5EA',
  color: 'white',
  padding: '12px 28px',
  border: 'none',
  borderRadius: '6px',
  fontSize: '16px',
  cursor: 'pointer',
  marginTop: '20px',
}

export default HomePage
