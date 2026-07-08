import { Routes, Route, Navigate } from 'react-router-dom'
import Login from './pages/Login'
import Members from './pages/Members'
import MemberDetail from './pages/MemberDetail'
import MemberForm from './pages/MemberForm'
import Reports from './pages/Reports'

function Protected({ children }) {
  const token = localStorage.getItem('token')
  const expiresAtRaw = localStorage.getItem('tokenExpiresAt')
  const expiresAt = expiresAtRaw ? Number(expiresAtRaw) : null

  if (!token) return <Navigate to="/login" replace />

  if (expiresAt && expiresAt < Date.now()) {
    localStorage.removeItem('token')
    localStorage.removeItem('tokenExpiresAt')
    return <Navigate to="/login" replace />
  }
  return children
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/" element={<Protected><Members /></Protected>} />
      <Route path="/members/new" element={<Protected><MemberForm /></Protected>} />
      <Route path="/members/:id" element={<Protected><MemberDetail /></Protected>} />
      <Route path="/members/:id/edit" element={<Protected><MemberForm /></Protected>} />
      <Route path="/reports" element={<Protected><Reports /></Protected>} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
