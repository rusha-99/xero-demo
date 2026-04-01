import axios from 'axios'

const BASE_URL = 'http://localhost:8080'

//test

const api = axios.create({
  baseURL: BASE_URL,
  withCredentials: true,
})

export const getAuthUrl = () => api.get('/auth/xero/url')
export const getAuthStatus = () => api.get('/auth/status')
export const refreshToken = () => api.post('/auth/refresh')
export const getContacts = () => api.get('/api/xero/contacts')
export const getInvoices = () => api.get('/api/xero/invoices')
export const getAccounts = () => api.get('/api/xero/accounts')
