import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { getReportSummary, getUnpaidMembers } from '../api/client'

function formatMoney(n) {
  if (n == null) return '0,00 ₺'
  return new Intl.NumberFormat('tr-TR', { style: 'currency', currency: 'TRY' }).format(n)
}

export default function Reports() {
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [err, setErr] = useState('')
  const currentYear = new Date().getFullYear()
  const years = Array.from({ length: 5 }, (_, i) => currentYear - i)
  const [year, setYear] = useState(currentYear)
  const [unpaid, setUnpaid] = useState([])
  const [unpaidLoading, setUnpaidLoading] = useState(false)
  const [unpaidErr, setUnpaidErr] = useState('')

  useEffect(() => {
    getReportSummary()
      .then(setData)
      .catch((e) => setErr(e.message))
      .finally(() => setLoading(false))
  }, [])

  useEffect(() => {
    setUnpaidLoading(true)
    setUnpaidErr('')
    getUnpaidMembers(year)
      .then(setUnpaid)
      .catch((e) => setUnpaidErr(e.message))
      .finally(() => setUnpaidLoading(false))
  }, [year])

  if (loading) return <div className="app"><p className="text-muted">Yükleniyor...</p></div>
  if (err) return <div className="app"><p style={{ color: '#dc2626' }}>{err}</p><Link to="/" className="btn btn-secondary">Liste</Link></div>
  if (!data) return null

  return (
    <div className="app">
      <header className="header">
        <h1>Rapor / Özet</h1>
        <Link to="/" className="btn btn-secondary">Üye listesi</Link>
      </header>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(200px, 1fr))', gap: '1rem', marginBottom: '1.5rem' }}>
        <div className="card" style={{ textAlign: 'center' }}>
          <div className="text-muted" style={{ fontSize: '0.9rem' }}>Toplam üye</div>
          <div style={{ fontSize: '1.75rem', fontWeight: 600 }}>{data.totalMembers}</div>
        </div>
        <div className="card" style={{ textAlign: 'center' }}>
          <div className="text-muted" style={{ fontSize: '0.9rem' }}>Aktif üyelik</div>
          <div style={{ fontSize: '1.75rem', fontWeight: 600 }}>{data.activeMemberships}</div>
        </div>
        <div className="card" style={{ textAlign: 'center' }}>
          <div className="text-muted" style={{ fontSize: '0.9rem' }}>Toplam aidat</div>
          <div style={{ fontSize: '1.75rem', fontWeight: 600 }}>{formatMoney(data.totalDuesAmount)}</div>
        </div>
      </div>

      <div className="card">
        <h2>Aidat özeti (yıla göre)</h2>
        {!data.duesByYear || data.duesByYear.length === 0 ? (
          <p className="text-muted">Henüz aidat kaydı yok.</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Yıl</th>
                  <th>Kayıt sayısı</th>
                  <th>Toplam tutar</th>
                </tr>
              </thead>
              <tbody>
                {data.duesByYear.map((row) => (
                  <tr key={row.year}>
                    <td>{row.year}</td>
                    <td>{row.count}</td>
                    <td>{formatMoney(row.totalAmount)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <div className="card" style={{ marginTop: '1.5rem' }}>
        <h2 className="mb-0" style={{ marginBottom: '0.75rem' }}>Ödenmemiş aidatlar (son 5 yıl)</h2>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.5rem', marginBottom: '1rem' }}>
          {years.map((y) => (
            <button
              key={y}
              type="button"
              className="btn btn-sm"
              style={{
                background: y === year ? '#2563eb' : '#e5e7eb',
                color: y === year ? '#fff' : '#374151',
              }}
              onClick={() => setYear(y)}
            >
              {y}
            </button>
          ))}
        </div>
        {unpaidLoading && <p className="text-muted">Yükleniyor...</p>}
        {unpaidErr && <p style={{ color: '#dc2626' }}>{unpaidErr}</p>}
        {!unpaidLoading && !unpaidErr && (
          unpaid.length === 0 ? (
            <p className="text-muted">Tüm üyelerin bu yıl için aidat kaydı var.</p>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Üye no</th>
                    <th>Ad Soyad</th>
                    <th>T.C. Kimlik No</th>
                  </tr>
                </thead>
                <tbody>
                  {unpaid.map((m) => (
                    <tr key={m.memberId}>
                      <td>{m.memberNumber}</td>
                      <td>{m.firstName} {m.lastName}</td>
                      <td>{m.nationalId}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )
        )}
      </div>
    </div>
  )
}
