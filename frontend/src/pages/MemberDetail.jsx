import { useState, useEffect } from 'react'
import { useParams, Link } from 'react-router-dom'
import {
  getMember, getMemberships, getDues,
  addMembership, updateMembership, deleteMembership,
  addDues, updateDues, deleteDues,
} from '../api/client'

function formatDate(s) {
  if (!s) return '—'
  return new Date(s).toLocaleDateString('tr-TR')
}

function formatMoney(n) {
  if (n == null) return '—'
  return new Intl.NumberFormat('tr-TR', { style: 'currency', currency: 'TRY' }).format(n)
}

export default function MemberDetail() {
  const { id } = useParams()
  const [member, setMember] = useState(null)
  const [memberships, setMemberships] = useState([])
  const [dues, setDues] = useState([])
  const [loading, setLoading] = useState(true)
  const [err, setErr] = useState('')
  const [showMembershipForm, setShowMembershipForm] = useState(false)
  const [showDuesForm, setShowDuesForm] = useState(false)
  const [editingMembershipId, setEditingMembershipId] = useState(null)
  const [editingDueId, setEditingDueId] = useState(null)
  const [membershipForm, setMembershipForm] = useState({ startDate: '', endDate: '', notes: '' })
  const [duesForm, setDuesForm] = useState({ year: new Date().getFullYear(), receiptDate: '', sequenceNo: '', amount: '' })
  const [submitting, setSubmitting] = useState(false)
  const [submitErr, setSubmitErr] = useState('')

  const load = () => {
    setLoading(true)
    setErr('')
    Promise.all([
      getMember(id),
      getMemberships(id),
      getDues(id),
    ])
      .then(([m, ms, d]) => {
        setMember(m)
        setMemberships(ms)
        setDues(d)
      })
      .catch((e) => setErr(e.message))
      .finally(() => setLoading(false))
  }

  useEffect(() => load(), [id])

  const openMembershipForm = (ms = null) => {
    setShowDuesForm(false)
    setEditingDueId(null)
    if (ms) {
      setEditingMembershipId(ms.membershipId)
      setMembershipForm({
        startDate: ms.startDate ? ms.startDate.slice(0, 10) : '',
        endDate: ms.endDate ? ms.endDate.slice(0, 10) : '',
        notes: ms.notes || '',
      })
    } else {
      setEditingMembershipId(null)
      setMembershipForm({ startDate: '', endDate: '', notes: '' })
    }
    setShowMembershipForm(true)
    setSubmitErr('')
  }

  const handleSaveMembership = async (e) => {
    e.preventDefault()
    setSubmitErr('')
    setSubmitting(true)
    try {
      const body = {
        startDate: membershipForm.startDate,
        endDate: membershipForm.endDate || null,
        notes: membershipForm.notes || null,
      }
      if (editingMembershipId) {
        await updateMembership(id, editingMembershipId, body)
      } else {
        await addMembership(id, body)
      }
      setMembershipForm({ startDate: '', endDate: '', notes: '' })
      setShowMembershipForm(false)
      setEditingMembershipId(null)
      load()
    } catch (e) {
      setSubmitErr(e.message)
    } finally {
      setSubmitting(false)
    }
  }

  const handleDeleteMembership = async (membershipId) => {
    if (!window.confirm('Bu üyelik kaydını silmek istediğinize emin misiniz?')) return
    try {
      await deleteMembership(id, membershipId)
      if (editingMembershipId === membershipId) {
        setShowMembershipForm(false)
        setEditingMembershipId(null)
      }
      load()
    } catch (e) {
      setSubmitErr(e.message)
    }
  }

  const openDuesForm = (d = null) => {
    setShowMembershipForm(false)
    setEditingMembershipId(null)
    if (d) {
      setEditingDueId(d.dueId)
      setDuesForm({
        year: d.year,
        receiptDate: d.receiptDate ? d.receiptDate.slice(0, 10) : '',
        sequenceNo: d.sequenceNo ?? '',
        amount: d.amount ?? '',
      })
    } else {
      setEditingDueId(null)
      setDuesForm({ year: new Date().getFullYear(), receiptDate: '', sequenceNo: '', amount: '' })
    }
    setShowDuesForm(true)
    setSubmitErr('')
  }

  const handleSaveDues = async (e) => {
    e.preventDefault()
    setSubmitErr('')
    setSubmitting(true)
    try {
      const body = {
        year: Number(duesForm.year),
        receiptDate: duesForm.receiptDate || null,
        sequenceNo: duesForm.sequenceNo ? Number(duesForm.sequenceNo) : null,
        amount: duesForm.amount ? Number(duesForm.amount) : null,
      }
      if (editingDueId) {
        await updateDues(id, editingDueId, body)
      } else {
        await addDues(id, body)
      }
      setDuesForm({ year: new Date().getFullYear(), receiptDate: '', sequenceNo: '', amount: '' })
      setShowDuesForm(false)
      setEditingDueId(null)
      load()
    } catch (e) {
      setSubmitErr(e.message)
    } finally {
      setSubmitting(false)
    }
  }

  const handleDeleteDues = async (dueId) => {
    if (!window.confirm('Bu aidat kaydını silmek istediğinize emin misiniz?')) return
    try {
      await deleteDues(id, dueId)
      if (editingDueId === dueId) {
        setShowDuesForm(false)
        setEditingDueId(null)
      }
      load()
    } catch (e) {
      setSubmitErr(e.message)
    }
  }

  if (loading || !member) {
    return (
      <div className="app">
        {loading && <p className="text-muted">Yükleniyor...</p>}
        {err && <p style={{ color: '#dc2626' }}>{err}</p>}
      </div>
    )
  }

  return (
    <div className="app">
      <header className="header">
        <h1>Üye: {member.memberNumber} – {member.firstName} {member.lastName}</h1>
        <div className="header-actions">
          <Link to={`/members/${id}/edit`} className="btn btn-primary">Düzenle</Link>
          <Link to="/" className="btn btn-secondary">Liste</Link>
        </div>
      </header>

      <div className="card">
        <h2>Kimlik ve adres</h2>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(200px, 1fr))', gap: '1rem' }}>
          <div><span className="text-muted">T.C. Kimlik No</span><br />{member.nationalId}</div>
          <div><span className="text-muted">Tabiiyet</span><br />{member.nationality || '—'}</div>
          <div><span className="text-muted">Baba adı</span><br />{member.fatherName || '—'}</div>
          <div><span className="text-muted">Anne adı</span><br />{member.motherName || '—'}</div>
          <div><span className="text-muted">Cinsiyet</span><br />{member.gender || '—'}</div>
          <div><span className="text-muted">Meslek</span><br />{member.occupation || '—'}</div>
          <div><span className="text-muted">E-posta</span><br />{member.email || '—'}</div>
          <div><span className="text-muted">Telefon</span><br />{member.phoneNumber || '—'}</div>
          <div><span className="text-muted">Üyelik karar tarihi / karar no</span><br />{member.decisionInfo || '—'}</div>
          <div><span className="text-muted">Doğum tarihi</span><br />{member.birthDate ? formatDate(member.birthDate) : '—'}</div>
          <div style={{ gridColumn: '1 / -1' }}><span className="text-muted">Adres</span><br />{member.address || '—'}</div>
        </div>
      </div>

      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.5rem' }}>
          <h2 className="mb-0">Üyelik kayıtları</h2>
          <button type="button" className="btn btn-sm btn-primary" onClick={() => openMembershipForm()}>
            Üyelik ekle
          </button>
        </div>
        {showMembershipForm && (
          <form onSubmit={handleSaveMembership} style={{ marginTop: '1rem', padding: '1rem', background: '#f9fafb', borderRadius: 8 }}>
            <div className="form-row">
              <div className="form-group">
                <label>Giriş tarihi *</label>
                <input type="date" value={membershipForm.startDate} onChange={(e) => setMembershipForm((f) => ({ ...f, startDate: e.target.value }))} required />
              </div>
              <div className="form-group">
                <label>Çıkış tarihi</label>
                <input type="date" value={membershipForm.endDate} onChange={(e) => setMembershipForm((f) => ({ ...f, endDate: e.target.value }))} />
              </div>
            </div>
            <div className="form-group">
              <label>Açıklama</label>
              <textarea value={membershipForm.notes} onChange={(e) => setMembershipForm((f) => ({ ...f, notes: e.target.value }))} />
            </div>
            {submitErr && <p style={{ color: '#dc2626', fontSize: '0.9rem' }}>{submitErr}</p>}
            <div style={{ display: 'flex', gap: '0.5rem', marginTop: '0.5rem' }}>
              <button type="submit" className="btn btn-primary btn-sm" disabled={submitting}>{submitting ? 'Kaydediliyor...' : (editingMembershipId ? 'Güncelle' : 'Kaydet')}</button>
              <button type="button" className="btn btn-secondary btn-sm" onClick={() => { setShowMembershipForm(false); setEditingMembershipId(null); }}>İptal</button>
            </div>
          </form>
        )}
        <div className="table-wrap" style={{ marginTop: '1rem' }}>
          <table>
            <thead>
              <tr><th>Giriş</th><th>Çıkış</th><th>Açıklama</th><th></th></tr>
            </thead>
            <tbody>
              {memberships.length === 0 ? (
                <tr><td colSpan={4} className="text-muted">Kayıt yok</td></tr>
              ) : (
                memberships.map((ms) => (
                  <tr key={ms.membershipId}>
                    <td>{formatDate(ms.startDate)}</td>
                    <td>{formatDate(ms.endDate)}</td>
                    <td>{ms.notes || '—'}</td>
                    <td>
                      <div className="table-actions">
                        <button type="button" className="btn btn-sm btn-secondary" onClick={() => openMembershipForm(ms)}>Düzenle</button>
                        <button type="button" className="btn btn-sm btn-danger" onClick={() => handleDeleteMembership(ms.membershipId)}>Sil</button>
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.5rem' }}>
          <h2 className="mb-0">Aidat kayıtları</h2>
          <button type="button" className="btn btn-sm btn-primary" onClick={() => openDuesForm()}>
            Aidat ekle
          </button>
        </div>
        {showDuesForm && (
          <form onSubmit={handleSaveDues} style={{ marginTop: '1rem', padding: '1rem', background: '#f9fafb', borderRadius: 8 }}>
            <div className="form-row">
              <div className="form-group">
                <label>Yıl *</label>
                <input type="number" min={1900} max={new Date().getFullYear()} value={duesForm.year} onChange={(e) => setDuesForm((f) => ({ ...f, year: e.target.value }))} required />
              </div>
              <div className="form-group">
                <label>Alındı belgesi tarihi</label>
                <input type="date" value={duesForm.receiptDate} onChange={(e) => setDuesForm((f) => ({ ...f, receiptDate: e.target.value }))} />
              </div>
            </div>
            <div className="form-row">
              <div className="form-group">
                <label>Sıra no</label>
                <input type="number" value={duesForm.sequenceNo} onChange={(e) => setDuesForm((f) => ({ ...f, sequenceNo: e.target.value }))} />
              </div>
              <div className="form-group">
                <label>Tutar (₺)</label>
                <input type="number" step="0.01" min={0} value={duesForm.amount} onChange={(e) => setDuesForm((f) => ({ ...f, amount: e.target.value }))} />
              </div>
            </div>
            {submitErr && <p style={{ color: '#dc2626', fontSize: '0.9rem' }}>{submitErr}</p>}
            <div style={{ display: 'flex', gap: '0.5rem', marginTop: '0.5rem' }}>
              <button type="submit" className="btn btn-primary btn-sm" disabled={submitting}>{submitting ? 'Kaydediliyor...' : (editingDueId ? 'Güncelle' : 'Kaydet')}</button>
              <button type="button" className="btn btn-secondary btn-sm" onClick={() => { setShowDuesForm(false); setEditingDueId(null); }}>İptal</button>
            </div>
          </form>
        )}
        <div className="table-wrap" style={{ marginTop: '1rem' }}>
          <table>
            <thead>
              <tr><th>Yıl</th><th>Belge tarihi</th><th>Sıra no</th><th>Tutar</th><th></th></tr>
            </thead>
            <tbody>
              {dues.length === 0 ? (
                <tr><td colSpan={5} className="text-muted">Kayıt yok</td></tr>
              ) : (
                dues.map((d) => (
                  <tr key={d.dueId}>
                    <td>{d.year}</td>
                    <td>{formatDate(d.receiptDate)}</td>
                    <td>{d.sequenceNo ?? '—'}</td>
                    <td>{formatMoney(d.amount)}</td>
                    <td>
                      <div className="table-actions">
                        <button type="button" className="btn btn-sm btn-secondary" onClick={() => openDuesForm(d)}>Düzenle</button>
                        <button type="button" className="btn btn-sm btn-danger" onClick={() => handleDeleteDues(d.dueId)}>Sil</button>
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}
