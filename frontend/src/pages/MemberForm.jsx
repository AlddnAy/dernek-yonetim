import { useState, useEffect } from 'react'
import { useParams, useNavigate, Link } from 'react-router-dom'
import { getMember, createMember, updateMember } from '../api/client'

const emptyForm = {
  memberNumber: '',
  firstName: '',
  lastName: '',
  nationalId: '',
  nationality: '',
  fatherName: '',
  motherName: '',
  gender: '',
  occupation: '',
  email: '',
  phoneNumber: '',
  decisionInfo: '',
  birthDate: '',
  address: '',
  photoUrl: '',
}

export default function MemberForm() {
  const { id } = useParams()
  const navigate = useNavigate()
  const isEdit = Boolean(id)
  const [form, setForm] = useState(emptyForm)
  const [loading, setLoading] = useState(isEdit)
  const [saving, setSaving] = useState(false)
  const [err, setErr] = useState('')

  useEffect(() => {
    if (!isEdit) return
    getMember(id)
      .then((m) => setForm({
        memberNumber: m.memberNumber ?? '',
        firstName: m.firstName ?? '',
        lastName: m.lastName ?? '',
        nationalId: m.nationalId ?? '',
        nationality: m.nationality ?? '',
        fatherName: m.fatherName ?? '',
        motherName: m.motherName ?? '',
        gender: m.gender ?? '',
        occupation: m.occupation ?? '',
        email: m.email ?? '',
        phoneNumber: m.phoneNumber ?? '',
        decisionInfo: m.decisionInfo ?? '',
        birthDate: m.birthDate ?? '',
        address: m.address ?? '',
        photoUrl: m.photoUrl ?? '',
      }))
      .catch((e) => setErr(e.message))
      .finally(() => setLoading(false))
  }, [id, isEdit])

  const handleChange = (e) => {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }))
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setErr('')
    setSaving(true)
    try {
      if (isEdit) {
        await updateMember(id, form)
        navigate(`/members/${id}`, { replace: true })
      } else {
        const created = await createMember(form)
        navigate(`/members/${created.memberId}`, { replace: true })
      }
    } catch (e) {
      setErr(e.message)
    } finally {
      setSaving(false)
    }
  }

  if (loading) return <div className="app"><p className="text-muted">Yükleniyor...</p></div>

  return (
    <div className="app">
      <header className="header">
        <h1>{isEdit ? 'Üye düzenle' : 'Yeni üye'}</h1>
        <Link to={isEdit ? `/members/${id}` : '/'} className="btn btn-secondary">Geri</Link>
      </header>

      {err && <p style={{ color: '#dc2626', marginBottom: '1rem' }}>{err}</p>}

      <div className="card">
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Üye numarası *</label>
            <input name="memberNumber" value={form.memberNumber} onChange={handleChange} required />
          </div>
          <div className="form-row">
            <div className="form-group">
              <label>Ad *</label>
              <input name="firstName" value={form.firstName} onChange={handleChange} required />
            </div>
            <div className="form-group">
              <label>Soyad *</label>
              <input name="lastName" value={form.lastName} onChange={handleChange} required />
            </div>
          </div>
          <div className="form-group">
            <label>T.C. Kimlik No * (11 rakam)</label>
            <input name="nationalId" value={form.nationalId} onChange={handleChange} maxLength={11} pattern="\d{11}" required />
          </div>
          <div className="form-group">
            <label>Tabiiyeti</label>
            <input name="nationality" value={form.nationality} onChange={handleChange} />
          </div>
          <div className="form-row">
            <div className="form-group">
              <label>Baba adı</label>
              <input name="fatherName" value={form.fatherName} onChange={handleChange} />
            </div>
            <div className="form-group">
              <label>Anne adı</label>
              <input name="motherName" value={form.motherName} onChange={handleChange} />
            </div>
          </div>
          <div className="form-row">
            <div className="form-group">
              <label>Cinsiyet</label>
              <select name="gender" value={form.gender} onChange={handleChange}>
                <option value="">—</option>
                <option value="Erkek">Erkek</option>
                <option value="Kadın">Kadın</option>
              </select>
            </div>
            <div className="form-group">
              <label>Meslek</label>
              <input name="occupation" value={form.occupation} onChange={handleChange} />
            </div>
          </div>
          <div className="form-row">
            <div className="form-group">
              <label>E-posta</label>
              <input name="email" type="email" value={form.email} onChange={handleChange} />
            </div>
            <div className="form-group">
              <label>Telefon</label>
              <input name="phoneNumber" value={form.phoneNumber} onChange={handleChange} placeholder="05xx xxx xx xx" maxLength={20} />
            </div>
          </div>
          <div className="form-group">
            <label>Üyelik karar tarihi / karar no</label>
            <input name="decisionInfo" value={form.decisionInfo} onChange={handleChange} placeholder="15/03/2026 / 123" maxLength={200} />
          </div>
          <div className="form-group">
            <label>Doğum tarihi</label>
            <input type="date" name="birthDate" value={form.birthDate} onChange={handleChange} />
          </div>
          <div className="form-group">
            <label>Yerleşim yeri (adres)</label>
            <textarea name="address" value={form.address} onChange={handleChange} />
          </div>
          <div className="form-group">
            <label>Fotoğraf URL</label>
            <input name="photoUrl" value={form.photoUrl} onChange={handleChange} placeholder="https://..." />
          </div>
          <div style={{ display: 'flex', gap: '0.5rem', marginTop: '1rem' }}>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Kaydediliyor...' : (isEdit ? 'Güncelle' : 'Kaydet')}
            </button>
            <Link to={isEdit ? `/members/${id}` : '/'} className="btn btn-secondary">İptal</Link>
          </div>
        </form>
      </div>
    </div>
  )
}
