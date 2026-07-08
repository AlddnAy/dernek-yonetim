import { useState, useEffect, useCallback } from 'react'
import { Link } from 'react-router-dom'
import { getMembers, deleteMember } from '../api/client'

const PAGE_SIZE = 20

const defaultSort = { sort: 'memberNumber', dir: 'asc' }

export default function Members() {
  const [list, setList] = useState([])
  const [page, setPage] = useState(0)
  const [totalElements, setTotalElements] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [loading, setLoading] = useState(true)
  const [err, setErr] = useState('')
  const [filters, setFilters] = useState({ memberId: '', memberNo: '', nationalId: '', name: '' })
  const [sort, setSort] = useState(defaultSort)

  const buildQuery = useCallback(() => {
    const memberId = filters.memberId.trim()
    const memberNo = filters.memberNo.trim()
    const nationalId = filters.nationalId.trim()
    const name = filters.name.trim()
    return {
      ...(memberId && { memberId }),
      ...(memberNo && { memberNo }),
      ...(nationalId && { nationalId }),
      ...(name && { name }),
      sort: sort.sort,
      dir: sort.dir,
    }
  }, [filters, sort])

  const load = useCallback((pageNum = 0) => {
    setLoading(true)
    setErr('')
    getMembers(pageNum, PAGE_SIZE, buildQuery())
      .then((data) => {
        setList(data.content || [])
        setTotalElements(data.totalElements ?? 0)
        setTotalPages(data.totalPages ?? 0)
        setPage(data.number ?? 0)
      })
      .catch((e) => setErr(e.message))
      .finally(() => setLoading(false))
  }, [buildQuery])

  useEffect(() => {
    load(0)
    // İlk yükleme; filtre yazarken otomatik istek atmıyoruz (sadece Ara ile).
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  const handleSearch = (e) => {
    e.preventDefault()
    load(0)
  }

  const handleClear = () => {
    setFilters({ memberId: '', memberNo: '', nationalId: '', name: '' })
    setSort(defaultSort)
    setLoading(true)
    setErr('')
    getMembers(0, PAGE_SIZE, { sort: defaultSort.sort, dir: defaultSort.dir })
      .then((data) => {
        setList(data.content || [])
        setTotalElements(data.totalElements ?? 0)
        setTotalPages(data.totalPages ?? 0)
        setPage(data.number ?? 0)
      })
      .catch((e) => setErr(e.message))
      .finally(() => setLoading(false))
  }

  const handlePage = (newPage) => {
    if (newPage < 0 || newPage >= totalPages) return
    load(newPage)
  }

  const setSortAndReload = (next) => {
    setSort(next)
    setLoading(true)
    setErr('')
    const memberId = filters.memberId.trim()
    const memberNo = filters.memberNo.trim()
    const nationalId = filters.nationalId.trim()
    const name = filters.name.trim()
    getMembers(0, PAGE_SIZE, {
      ...(memberId && { memberId }),
      ...(memberNo && { memberNo }),
      ...(nationalId && { nationalId }),
      ...(name && { name }),
      sort: next.sort,
      dir: next.dir,
    })
      .then((data) => {
        setList(data.content || [])
        setTotalElements(data.totalElements ?? 0)
        setTotalPages(data.totalPages ?? 0)
        setPage(data.number ?? 0)
      })
      .catch((e) => setErr(e.message))
      .finally(() => setLoading(false))
  }

  const handleDelete = async (id, name) => {
    if (!window.confirm(`"${name}" üyesini silmek istediğinize emin misiniz? İlişkili üyelik ve aidat kayıtları da silinecektir.`)) return
    try {
      await deleteMember(id)
      load(list.length === 1 && page > 0 ? page - 1 : page)
    } catch (e) {
      setErr(e.message)
    }
  }

  const handleLogout = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('tokenExpiresAt')
    window.location.href = '/login'
  }

  const sortBtnClass = (key, dir) => {
    const active = sort.sort === key && sort.dir === dir
    return `btn btn-sm ${active ? 'btn-primary' : 'btn-secondary'}`
  }

  return (
    <div className="app">
      <header className="header">
        <h1>Üyeler</h1>
        <div className="header-actions">
          <Link to="/reports" className="btn btn-secondary">Rapor</Link>
          <Link to="/members/new" className="btn btn-primary">Yeni üye</Link>
          <button type="button" className="btn btn-secondary" onClick={handleLogout}>Çıkış</button>
        </div>
      </header>

      <div className="card search-card">
        <h2 className="search-card-title">Arama</h2>
        <form className="search-form" onSubmit={handleSearch}>
          <div className="form-group search-field">
            <label>Üye ID (teknik)</label>
            <input
              type="number"
              min={1}
              placeholder="No"
              value={filters.memberId}
              onChange={(e) => setFilters((f) => ({ ...f, memberId: e.target.value }))}
            />
          </div>
          <div className="form-group search-field">
            <label>Üye no</label>
            <input
              type="text"
              placeholder="Defter üye no"
              value={filters.memberNo}
              onChange={(e) => setFilters((f) => ({ ...f, memberNo: e.target.value }))}
            />
          </div>
          <div className="form-group search-field">
            <label>T.C. kimlik no</label>
            <input
              type="text"
              inputMode="numeric"
              maxLength={11}
              placeholder="11 rakam"
              value={filters.nationalId}
              onChange={(e) => setFilters((f) => ({ ...f, nationalId: e.target.value.replace(/\D/g, '') }))}
            />
          </div>
          <div className="form-group search-field">
            <label>Ad veya soyad</label>
            <input
              type="text"
              placeholder="İsim ile ara"
              value={filters.name}
              onChange={(e) => setFilters((f) => ({ ...f, name: e.target.value }))}
            />
          </div>
          <div className="search-actions">
            <button type="submit" className="btn btn-primary">Ara</button>
            <button type="button" className="btn btn-secondary" onClick={handleClear}>Temizle</button>
          </div>
        </form>
      </div>

      <div className="card sort-card">
        <span className="sort-label">Sırala</span>
        <div className="sort-buttons" role="group" aria-label="Liste sıralama">
          <button type="button" className={sortBtnClass('memberNumber', 'asc')} onClick={() => setSortAndReload({ sort: 'memberNumber', dir: 'asc' })}>
            Üye no (küçük → büyük)
          </button>
          <button type="button" className={sortBtnClass('memberNumber', 'desc')} onClick={() => setSortAndReload({ sort: 'memberNumber', dir: 'desc' })}>
            Üye no (büyük → küçük)
          </button>
          <button type="button" className={sortBtnClass('name', 'asc')} onClick={() => setSortAndReload({ sort: 'name', dir: 'asc' })}>
            İsim (A → Z)
          </button>
          <button type="button" className={sortBtnClass('name', 'desc')} onClick={() => setSortAndReload({ sort: 'name', dir: 'desc' })}>
            İsim (Z → A)
          </button>
        </div>
      </div>

      {loading && <p className="text-muted">Yükleniyor...</p>}
      {err && <p className="error-text">{err}</p>}

      {!loading && !err && (
        <>
          <p className="text-muted list-meta">
            Toplam {totalElements} üye
            {totalPages > 1 && ` · Sayfa ${page + 1} / ${totalPages}`}
          </p>
          <div className="card list-card">
            <div className="table-wrap">
              <table className="members-table">
                <thead>
                  <tr>
                    <th>Üye no</th>
                    <th>Ad Soyad</th>
                    <th>T.C. Kimlik No</th>
                    <th>Telefon</th>
                    <th>İşlemler</th>
                  </tr>
                </thead>
                <tbody>
                  {list.length === 0 ? (
                    <tr><td colSpan={5} className="text-muted">Kayıt bulunamadı. Filtreleri değiştirin veya yeni üye ekleyin.</td></tr>
                  ) : (
                    list.map((m) => (
                      <tr key={m.memberId}>
                        <td data-label="Üye no">{m.memberNumber}</td>
                        <td data-label="Ad Soyad">{m.firstName} {m.lastName}</td>
                        <td data-label="T.C.">{m.nationalId}</td>
                        <td data-label="Telefon">{m.phoneNumber || '—'}</td>
                        <td className="td-actions" data-label="İşlemler">
                          <div className="table-actions">
                            <Link to={`/members/${m.memberId}`} className="btn btn-sm btn-secondary">Detay</Link>
                            <Link to={`/members/${m.memberId}/edit`} className="btn btn-sm btn-secondary">Düzenle</Link>
                            <button type="button" className="btn btn-sm btn-danger" onClick={() => handleDelete(m.memberId, `${m.firstName} ${m.lastName}`)}>Sil</button>
                          </div>
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
            {totalPages > 1 && (
              <div className="pagination">
                <button type="button" className="btn btn-secondary btn-sm" onClick={() => handlePage(page - 1)} disabled={page === 0}>Önceki</button>
                <span className="text-muted pagination-info">Sayfa {page + 1} / {totalPages}</span>
                <button type="button" className="btn btn-secondary btn-sm" onClick={() => handlePage(page + 1)} disabled={page >= totalPages - 1}>Sonraki</button>
              </div>
            )}
          </div>
        </>
      )}
    </div>
  )
}
