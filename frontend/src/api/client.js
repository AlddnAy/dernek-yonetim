const BASE = '' // Vite proxy ile /api -> localhost:8085

function getToken() {
  return localStorage.getItem('token')
}

function getTokenExpiresAt() {
  const v = localStorage.getItem('tokenExpiresAt')
  return v ? Number(v) : null
}

export async function api(path, options = {}) {
  const token = getToken()
  const expiresAt = getTokenExpiresAt()

  if (token && expiresAt && expiresAt < Date.now()) {
    localStorage.removeItem('token')
    localStorage.removeItem('tokenExpiresAt')
    window.location.href = '/login'
    throw new Error('Oturum süresi doldu')
  }
  const headers = {
    'Content-Type': 'application/json',
    ...options.headers,
  }
  if (token) headers['Authorization'] = `Bearer ${token}`

  const res = await fetch(`${BASE}${path}`, { ...options, headers })
  if (res.status === 401) {
    localStorage.removeItem('token')
    window.location.href = '/login'
    throw new Error('Oturum sonlandı')
  }
  return res
}

export async function login(username, password) {
  const res = await fetch(`${BASE}/api/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, password }),
  })
  if (!res.ok) return { ok: false, status: res.status }
  const data = await res.json()
  if (data.token) {
    localStorage.setItem('token', data.token)
    if (data.expiresAtMs) {
      localStorage.setItem('tokenExpiresAt', String(data.expiresAtMs))
    }
  }
  return { ok: true, data }
}

export async function whoami() {
  const res = await api('/api/auth/whoami')
  if (!res.ok) return null
  return res.json()
}

// Members – sayfalama (page 0-based, size varsayılan 20) + filtreler opsiyonel
export async function getMembers(page = 0, size = 20, filters = {}) {
  const params = new URLSearchParams()
  params.set('page', page)
  params.set('size', size)
  if (filters.memberId != null && filters.memberId !== '') params.set('memberId', filters.memberId)
  if (filters.memberNo != null && filters.memberNo !== '') params.set('memberNo', filters.memberNo)
  if (filters.nationalId != null && filters.nationalId !== '') params.set('nationalId', filters.nationalId)
  if (filters.name != null && filters.name !== '') params.set('name', filters.name)
  if (filters.sort != null && filters.sort !== '') params.set('sort', filters.sort)
  if (filters.dir != null && filters.dir !== '') params.set('dir', filters.dir)
  const res = await api(`/api/members?${params.toString()}`)
  if (!res.ok) throw new Error('Üyeler yüklenemedi')
  return res.json()
}

export async function deleteMember(id) {
  const res = await api(`/api/members/${id}`, { method: 'DELETE' })
  if (!res.ok) throw new Error('Üye silinemedi')
}

export async function getMember(id) {
  const res = await api(`/api/members/${id}`)
  if (!res.ok) throw new Error('Üye bulunamadı')
  return res.json()
}

export async function createMember(body) {
  const res = await api('/api/members', { method: 'POST', body: JSON.stringify(body) })
  if (!res.ok) throw new Error('Kayıt eklenemedi')
  return res.json()
}

export async function updateMember(id, body) {
  const res = await api(`/api/members/${id}`, { method: 'PUT', body: JSON.stringify(body) })
  if (!res.ok) throw new Error('Güncellenemedi')
  return res.json()
}

// Membership
export async function getMemberships(memberId) {
  const res = await api(`/api/members/${memberId}/membership`)
  if (!res.ok) throw new Error('Üyelikler yüklenemedi')
  return res.json()
}

export async function addMembership(memberId, body) {
  const res = await api(`/api/members/${memberId}/membership`, { method: 'POST', body: JSON.stringify(body) })
  if (!res.ok) throw new Error('Üyelik eklenemedi')
  return res.json()
}

export async function updateMembership(memberId, membershipId, body) {
  const res = await api(`/api/members/${memberId}/membership/${membershipId}`, { method: 'PUT', body: JSON.stringify(body) })
  if (!res.ok) throw new Error('Üyelik güncellenemedi')
  return res.json()
}

export async function deleteMembership(memberId, membershipId) {
  const res = await api(`/api/members/${memberId}/membership/${membershipId}`, { method: 'DELETE' })
  if (!res.ok) throw new Error('Üyelik silinemedi')
}

// Dues
export async function getDues(memberId) {
  const res = await api(`/api/members/${memberId}/dues`)
  if (!res.ok) throw new Error('Aidatlar yüklenemedi')
  return res.json()
}

export async function addDues(memberId, body) {
  const res = await api(`/api/members/${memberId}/dues`, { method: 'POST', body: JSON.stringify(body) })
  if (!res.ok) throw new Error('Aidat eklenemedi')
  return res.json()
}

export async function updateDues(memberId, dueId, body) {
  const res = await api(`/api/members/${memberId}/dues/${dueId}`, { method: 'PUT', body: JSON.stringify(body) })
  if (!res.ok) throw new Error('Aidat güncellenemedi')
  return res.json()
}

export async function deleteDues(memberId, dueId) {
  const res = await api(`/api/members/${memberId}/dues/${dueId}`, { method: 'DELETE' })
  if (!res.ok) throw new Error('Aidat silinemedi')
}

// Raporlar
export async function getReportSummary() {
  const res = await api('/api/reports/summary')
  if (!res.ok) throw new Error('Rapor yüklenemedi')
  return res.json()
}

export async function getUnpaidMembers(year) {
  const params = new URLSearchParams()
  if (year) params.set('year', year)
  const res = await api(`/api/reports/unpaid?${params.toString()}`)
  if (!res.ok) throw new Error('Ödemeyen üyeler yüklenemedi')
  return res.json()
}
