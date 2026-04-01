import React, { useEffect, useState } from 'react'
import { getContacts, getInvoices, getAccounts } from '../api/xeroApi'
import { Link } from 'react-router-dom'

const DashboardPage = () => {
  const [stats, setStats] = useState({ contacts: 0, invoices: 0, accounts: 0 })
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    Promise.all([getContacts(), getInvoices(), getAccounts()])
      .then(([contacts, invoices, accounts]) => {
        setStats({
          contacts: contacts.data?.Contacts?.length || 0,
          invoices: invoices.data?.Invoices?.length || 0,
          accounts: accounts.data?.Accounts?.length || 0,
        })
      })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <p>Loading Xero data...</p>
  if (error)
    return (
      <p style={{ color: 'red' }}>
        Error: {error}. <a href="/">Re-authenticate</a>
      </p>
    )

  const cards = [
    {
      label: 'Contacts',
      count: stats.contacts,
      link: '/contacts',
      color: '#13B5EA',
    },
    {
      label: 'Invoices',
      count: stats.invoices,
      link: '/invoices',
      color: '#FF6B6B',
    },
    {
      label: 'Accounts',
      count: stats.accounts,
      link: '/dashboard',
      color: '#4CAF50',
    },
  ]

  return (
    <div>
      <h2>Dashboard</h2>
      <div style={{ display: 'flex', gap: '20px', flexWrap: 'wrap' }}>
        {cards.map((card) => (
          <Link
            to={card.link}
            key={card.label}
            style={{ textDecoration: 'none' }}
          >
            <div
              style={{
                background: card.color,
                color: 'white',
                padding: '30px 40px',
                borderRadius: '12px',
                textAlign: 'center',
                minWidth: '160px',
                cursor: 'pointer',
              }}
            >
              <div style={{ fontSize: '42px', fontWeight: 'bold' }}>
                {card.count}
              </div>
              <div style={{ fontSize: '18px' }}>{card.label}</div>
            </div>
          </Link>
        ))}
      </div>
    </div>
  )
}

export default DashboardPage
