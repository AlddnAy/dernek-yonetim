import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { login } from '../api/client'

export default function Login() {
  const navigate = useNavigate()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    const result = await login(username, password)
    if (result.ok) {
      navigate('/', { replace: true })
    } else {
      setError(result.status === 401 ? 'Geçersiz kullanıcı adı veya şifre.' : 'Giriş yapılamadı.')
    }
  }

  return (
    <div className="login-page">
      <div className="login-box">
        <h1>Dernek Üye Kayıt</h1>
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Kullanıcı adı</label>
            <input
              type="text"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              autoComplete="username"
              required
            />
          </div>
          <div className="form-group">
            <label>Şifre</label>
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              autoComplete="current-password"
              required
            />
          </div>
          {error && <div className="login-error">{error}</div>}
          <button type="submit" className="btn btn-primary" style={{ width: '100%', marginTop: '0.5rem' }}>
            Giriş
          </button>
        </form>
      </div>
    </div>
  )
}
