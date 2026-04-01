import React from 'react'
import { Link } from 'react-router-dom'

const Navbar = () => (
  <nav
    style={{
      background: '#13B5EA',
      padding: '10px 20px',
      display: 'flex',
      gap: '20px',
    }}
  >
    <Link
      to="/"
      style={{ color: 'white', textDecoration: 'none', fontWeight: 'bold' }}
    >
      Xero Demo
    </Link>
    <Link to="/dashboard" style={{ color: 'white', textDecoration: 'none' }}>
      Dashboard
    </Link>
    <Link to="/contacts" style={{ color: 'white', textDecoration: 'none' }}>
      Contacts
    </Link>
    <Link to="/invoices" style={{ color: 'white', textDecoration: 'none' }}>
      Invoices
    </Link>
  </nav>
)

export default Navbar
