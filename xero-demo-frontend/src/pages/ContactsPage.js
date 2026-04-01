import React, { useEffect, useState } from 'react'
import { getContacts } from '../api/xeroApi'

const ContactsPage = () => {
  const [contacts, setContacts] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    getContacts()
      .then((res) => setContacts(res.data?.Contacts || []))
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <p>Loading contacts...</p>
  if (error) return <p style={{ color: 'red' }}>Error: {error}</p>

  return (
    <div>
      <h2>Contacts ({contacts.length})</h2>
      <table style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead>
          <tr style={{ background: '#13B5EA', color: 'white' }}>
            <th style={th}>Name</th>
            <th style={th}>Email</th>
            <th style={th}>Status</th>
            <th style={th}>Type</th>
          </tr>
        </thead>
        <tbody>
          {contacts.map((contact) => (
            <tr
              key={contact.ContactID}
              style={{ borderBottom: '1px solid #eee' }}
            >
              <td style={td}>{contact.Name}</td>
              <td style={td}>{contact.EmailAddress || '-'}</td>
              <td style={td}>
                <span
                  style={{
                    background:
                      contact.ContactStatus === 'ACTIVE' ? '#4CAF50' : '#ccc',
                    color: 'white',
                    padding: '2px 8px',
                    borderRadius: '12px',
                    fontSize: '12px',
                  }}
                >
                  {contact.ContactStatus}
                </span>
              </td>
              <td style={td}>
                {contact.IsSupplier ? '🏭 Supplier' : ''}
                {contact.IsCustomer ? '🛒 Customer' : ''}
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

export default ContactsPage
