import React, { useEffect, useState } from 'react'
import { getInvoices } from '../api/xeroApi'

const InvoicesPage = () => {
  const [invoices, setInvoices] = useState([])
  const [filter, setFilter] = useState('ALL')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    getInvoices()
      .then((res) => setInvoices(res.data?.Invoices || []))
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false))
  }, [])

  const filtered =
    filter === 'ALL'
      ? invoices
      : invoices.filter((inv) => inv.Status === filter)

  const statusColor = {
    PAID: '#4CAF50',
    AUTHORISED: '#13B5EA',
    DRAFT: '#FF9800',
    VOIDED: '#ccc',
  }

  if (loading) return <p>Loading invoices...</p>
  if (error) return <p style={{ color: 'red' }}>Error: {error}</p>

  return (
    <div>
      <h2>Invoices ({filtered.length})</h2>

      <div style={{ marginBottom: '16px', display: 'flex', gap: '8px' }}>
        {['ALL', 'AUTHORISED', 'PAID', 'DRAFT'].map((status) => (
          <button
            key={status}
            onClick={() => setFilter(status)}
            style={{
              padding: '6px 14px',
              borderRadius: '20px',
              border: 'none',
              cursor: 'pointer',
              background: filter === status ? '#13B5EA' : '#eee',
              color: filter === status ? 'white' : '#333',
            }}
          >
            {status}
          </button>
        ))}
      </div>

      <table style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead>
          <tr style={{ background: '#13B5EA', color: 'white' }}>
            <th style={th}>Invoice #</th>
            <th style={th}>Contact</th>
            <th style={th}>Date</th>
            <th style={th}>Due Date</th>
            <th style={th}>Amount Due</th>
            <th style={th}>Status</th>
          </tr>
        </thead>
        <tbody>
          {filtered.map((inv) => (
            <tr key={inv.InvoiceID} style={{ borderBottom: '1px solid #eee' }}>
              <td style={td}>
                {inv.InvoiceNumber || inv.InvoiceID?.slice(0, 8)}
              </td>
              <td style={td}>{inv.Contact?.Name || '-'}</td>
              <td style={td}>{inv.DateString?.slice(0, 10) || '-'}</td>
              <td style={td}>{inv.DueDateString?.slice(0, 10) || '-'}</td>
              <td style={td}>
                {inv.CurrencyCode} {inv.AmountDue?.toFixed(2)}
              </td>
              <td style={td}>
                <span
                  style={{
                    background: statusColor[inv.Status] || '#ccc',
                    color: 'white',
                    padding: '2px 8px',
                    borderRadius: '12px',
                    fontSize: '12px',
                  }}
                >
                  {inv.Status}
                </span>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

const th = { padding: '12px 16px', textAlign: 'left' }
const td = { padding: '10px 16px' }

export default InvoicesPage
