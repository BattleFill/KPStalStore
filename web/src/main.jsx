import React, { useCallback, useEffect, useMemo, useState } from 'react'
import { createRoot } from 'react-dom/client'
import {
  BrowserRouter,
  Routes,
  Route,
  NavLink,
  Navigate,
  useNavigate,
  useParams,
  useLocation,
} from 'react-router-dom'

import './styles.css'
import { api } from './api'
import { AuthProvider, useAuth, LoginForm } from './auth'

const ROLE_OPTIONS = ['USER', 'SUPPORT', 'ADMIN']
const TICKET_STATUSES = ['OPEN', 'IN_PROGRESS', 'RESOLVED', 'REJECTED']
const LOT_STATUSES = ['ACTIVE', 'RESERVED', 'SOLD', 'CANCELLED']

const DEFAULT_CATEGORY_OPTION = { value: '', label: 'Все категории' }
const DEFAULT_RARITY_OPTION = { value: '', label: 'Любая редкость' }

function StatusBadge({ status }) {
  if (!status) return null
  return <span className={`badge badge--status-${status}`}>{status}</span>
}

function formatPrice(value) {
  if (value == null) return '-'
  try {
    return `${Number(value).toLocaleString('ru-RU')} ₽`
  } catch {
    return `${value} ₽`
  }
}

function normalizeLabel(value) {
  if (!value) return ''
  return value.replace(/_/g, ' ').replace(/\b\w/g, (c) => c.toUpperCase())
}

function useItemFilterOptions() {
  const [options, setOptions] = useState({ categories: [DEFAULT_CATEGORY_OPTION], rarities: [DEFAULT_RARITY_OPTION] })

  useEffect(() => {
    api.listCategoryOptions()
      .then(data => {
        const categories = Array.from(new Set(data.map(opt => opt.category).filter(Boolean)))
          .map(value => ({ value, label: normalizeLabel(value) }))
        const rarities = Array.from(new Set(data.map(opt => opt.rarity).filter(Boolean)))
          .map(value => ({ value, label: normalizeLabel(value) }))
        setOptions({
          categories: [DEFAULT_CATEGORY_OPTION, ...categories],
          rarities: [DEFAULT_RARITY_OPTION, ...rarities],
        })
      })
      .catch(() => setOptions({ categories: [DEFAULT_CATEGORY_OPTION], rarities: [DEFAULT_RARITY_OPTION] }))
  }, [])

  return options
}

function PageLoader({ loading, error, children }) {
  if (loading) return <div className="empty-state">Загрузка...</div>
  if (error) return <div className="empty-state">Ошибка: {error}</div>
  return children
}

function Pagination({ page, totalPages, onChange }) {
  if (!totalPages || totalPages <= 1) return null
  return (
    <div className="form-row" style={{ justifyContent: 'space-between', marginTop: 16 }}>
      <button className="link-btn" type="button" disabled={page === 0} onClick={() => onChange(Math.max(0, page - 1))}>
        ← Назад
      </button>
      <span>Страница {page + 1} из {totalPages}</span>
      <button
        className="link-btn"
        type="button"
        disabled={page + 1 >= totalPages}
        onClick={() => onChange(Math.min(totalPages - 1, page + 1))}
      >
        Вперёд →
      </button>
    </div>
  )
}

function RequireAuth({ roles = ROLE_OPTIONS, children }) {
  const { user, loading } = useAuth()
  const location = useLocation()

  if (loading) return <div className="empty-state">Загрузка...</div>
  if (!user) return <Navigate to="/login" state={{ from: location }} replace />
  if (roles.length && !roles.includes(user.role)) {
    return <div className="empty-state">Недостаточно прав для просмотра раздела</div>
  }
  return children
}

function Layout({ children }) {
  const { user, logout, loading } = useAuth()
  const links = useMemo(() => {
    const items = [
      { to: '/', label: 'Главная', end: true },
      { to: '/items', label: 'Каталог' },
      { to: '/lots', label: 'Лоты' },
    ]
    if (user) items.push({ to: '/my-lots', label: 'Мои лоты' })
    if (user && (user.role === 'SUPPORT' || user.role === 'ADMIN')) items.push({ to: '/support', label: 'Поддержка' })
    if (user?.role === 'ADMIN') items.push({ to: '/admin', label: 'Админ' })
    return items
  }, [user])

  return (
    <div className="app-shell">
      <header className="app-header">
        <div className="app-header__inner">
          <NavLink to="/" className="brand">StalStore</NavLink>
          <div className="nav-links">
            {links.map(link => (
              <NavLink key={link.to} to={link.to} end={link.end} className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}>
                {link.label}
              </NavLink>
            ))}
          </div>
          <div className="nav-right">
            {user ? (
              <>
                <span className="avatar-chip">{user.username} · {user.role}</span>
                <button className="link-btn" onClick={logout}>Выйти</button>
              </>
            ) : (
              <NavLink className="link-btn link-btn--primary" to="/login">Войти</NavLink>
            )}
          </div>
        </div>
      </header>
      <main className="app-main">
        {loading ? <div className="empty-state">Загрузка...</div> : children}
      </main>
      <footer className="app-footer">© {new Date().getFullYear()} StalStore</footer>
    </div>
  )
}

function HomePage() {
  const navigate = useNavigate()
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')
  const [snapshot, setSnapshot] = useState({ items: 0, lots: 0 })
  const [previewItems, setPreviewItems] = useState([])
  const [previewLots, setPreviewLots] = useState([])

  useEffect(() => {
    setIsLoading(true)
    Promise.all([
      api.listItems({ size: 4 }),
      api.listLots({ status: 'ACTIVE', size: 4 }),
    ])
      .then(([itemsRes, lotsRes]) => {
        setPreviewItems(itemsRes?.content ?? [])
        setPreviewLots(lotsRes?.content ?? [])
        setSnapshot({
          items: itemsRes?.totalElements ?? itemsRes?.content?.length ?? 0,
          lots: lotsRes?.totalElements ?? lotsRes?.content?.length ?? 0,
        })
      })
      .catch((err) => setError(err.message))
      .finally(() => setIsLoading(false))
  }, [])

  return (
    <PageLoader loading={isLoading} error={error}>
      <section className="hero-card">
        <h1>Цифровой рынок StalStore</h1>
        <p className="muted">Просматривайте редкие предметы, отслеживайте публичные лоты и управляйте поддержкой прямо из веб-версии.</p>
        <div className="hero-actions">
          <button className="button button--primary" onClick={() => navigate('/items')}>Каталог</button>
          <button className="button button--ghost" onClick={() => navigate('/lots')}>Ленты лотов</button>
        </div>
        <div className="cards-grid">
          <div className="card">
            <div className="muted">Предметов в базе</div>
            <div className="stat-value">{snapshot.items}</div>
          </div>
          <div className="card">
            <div className="muted">Активных лотов</div>
            <div className="stat-value">{snapshot.lots}</div>
          </div>
        </div>
      </section>

      <h2 className="section-title">Популярные предметы</h2>
      {previewItems.length === 0 ? (
        <div className="empty-state">Нет данных</div>
      ) : (
        <div className="items-grid">
          {previewItems.map(item => (
            <div className="card item-card" key={item.id}>
              {item.imageThumb && (
                <img
                  className="item-card__image"
                  src={`data:image/png;base64,${item.imageThumb}`}
                  alt={item.name}
                />
              )}
              <h3>{item.name}</h3>
              <p className="muted">{normalizeLabel(item.category)} · {normalizeLabel(item.rarity)}</p>
              <p>{item.description?.slice(0, 90)}{item.description?.length > 90 ? '…' : ''}</p>
              <button className="link-btn" onClick={() => navigate(`/lots?itemId=${item.id}`)}>Смотреть лоты</button>
            </div>
          ))}
        </div>
      )}

      <h2 className="section-title">Последние лоты</h2>
      {previewLots.length === 0 ? (
        <div className="empty-state">Лотов нет</div>
      ) : (
        <div className="items-grid">
          {previewLots.map(lot => (
            <div className="card item-card" key={lot.id}>
              <div className="page-heading">
                <h3>{lot.title}</h3>
                <StatusBadge status={lot.status} />
              </div>
              <p className="muted">{lot.itemName}</p>
              <p>{lot.description?.slice(0, 80)}{lot.description?.length > 80 ? '…' : ''}</p>
              <strong>{formatPrice(lot.price)}</strong>
              <button className="link-btn" onClick={() => navigate(`/lots/${lot.id}`)}>Подробнее</button>
            </div>
          ))}
        </div>
      )}
    </PageLoader>
  )
}

function ItemsPage() {
  const { categories, rarities } = useItemFilterOptions()
  const [filters, setFilters] = useState({ q: '', category: '', rarity: '' })
  const [page, setPage] = useState(0)
  const [data, setData] = useState({ content: [], totalPages: 0 })
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [selectedItem, setSelectedItem] = useState(null)
  const [itemLots, setItemLots] = useState({ content: [], totalElements: 0 })
  const [itemLotsLoading, setItemLotsLoading] = useState(false)
  const [itemLotsError, setItemLotsError] = useState('')

  const fetchItems = useCallback(() => {
    setLoading(true)
    api.listItems({ ...filters, page, size: 12 })
      .then(res => {
        setData(res)
        setError('')
      })
      .catch(err => setError(err.message))
      .finally(() => setLoading(false))
  }, [filters, page])

  useEffect(() => {
    fetchItems()
  }, [fetchItems])

  const fetchItemLots = useCallback((itemId) => {
    if (!itemId) return
    setItemLotsLoading(true)
    setItemLotsError('')
    api.listLots({ itemId, status: 'ACTIVE', size: 10 })
      .then(res => setItemLots(res))
      .catch(err => setItemLotsError(err.message))
      .finally(() => setItemLotsLoading(false))
  }, [])

  const handleFilterChange = (field, value) => {
    setPage(0)
    setFilters(prev => ({ ...prev, [field]: value }))
  }

  const handleSelectItem = (item) => {
    setSelectedItem(item)
    fetchItemLots(item.id)
  }

  return (
    <section>
      <div className="page-heading">
        <div>
          <h2>Каталог предметов</h2>
          <p className="muted">Просмотр и фильтрация по категориям и редкости</p>
        </div>
      </div>
      <div className="filters-bar">
        <input placeholder="Поиск" value={filters.q} onChange={e => handleFilterChange('q', e.target.value)} />
        <select value={filters.category} onChange={e => handleFilterChange('category', e.target.value)}>
          {categories.map(opt => <option key={opt.value ?? 'all'} value={opt.value}>{opt.label}</option>)}
        </select>
        <select value={filters.rarity} onChange={e => handleFilterChange('rarity', e.target.value)}>
          {rarities.map(opt => <option key={opt.value ?? 'all'} value={opt.value}>{opt.label}</option>)}
        </select>
      </div>
      <PageLoader loading={loading} error={error}>
        {data?.content?.length ? (
          <>
            <div className="items-grid">
              {data.content.map(item => (
                <div
                  role="button"
                  tabIndex={0}
                  onClick={() => handleSelectItem(item)}
                  onKeyDown={(e) => { if (e.key === 'Enter') handleSelectItem(item) }}
                  className={`card item-card ${selectedItem?.id === item.id ? 'card--active' : ''}`}
                  key={item.id}
                >
                  {item.imageThumb && (
                    <img
                      className="item-card__image"
                      src={`data:image/png;base64,${item.imageThumb}`}
                      alt={item.name}
                    />
                  )}
                  <h3>{item.name}</h3>
                  <p className="muted">{normalizeLabel(item.category)} · {normalizeLabel(item.rarity)}</p>
                  <p>{item.description || 'Описание отсутствует'}</p>
                  <button
                    className="link-btn"
                    type="button"
                    onClick={(e) => { e.stopPropagation(); handleSelectItem(item) }}
                  >
                    Смотреть продажи
                  </button>
                </div>
              ))}
            </div>
            <Pagination page={data.number ?? page} totalPages={data.totalPages ?? 0} onChange={setPage} />
            {selectedItem && (
              <div className="card" style={{ marginTop: 24 }}>
                <div className="page-heading">
                  <div>
                    <h3>Продажи по {selectedItem.name}</h3>
                    <p className="muted">Активные лоты для выбранного предмета</p>
                  </div>
                  <span className="chip">Найдено: {itemLots.totalElements ?? itemLots.content?.length ?? 0}</span>
                </div>
                {itemLotsLoading && <div className="empty-state">Загрузка продаж...</div>}
                {itemLotsError && <div className="empty-state">Ошибка: {itemLotsError}</div>}
                {!itemLotsLoading && !itemLotsError && (
                  itemLots?.content?.length ? (
                    <div className="table-wrapper">
                      <table className="table table--dense">
                        <thead>
                          <tr>
                            <th>ID</th>
                            <th>Лот</th>
                            <th>Статус</th>
                            <th>Цена</th>
                            <th>Продавец</th>
                          </tr>
                        </thead>
                        <tbody>
                          {itemLots.content.map(lot => (
                            <tr key={lot.id}>
                              <td>#{lot.id}</td>
                              <td>{lot.title}</td>
                              <td><StatusBadge status={lot.status} /></td>
                              <td>{formatPrice(lot.price)}</td>
                              <td>{lot.sellerUsername ?? lot.sellerId}</td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  ) : (
                    <div className="empty-state">По предмету продаж нет</div>
                  )
                )}
              </div>
            )}
          </>
        ) : (
          <div className="empty-state">Ничего не найдено</div>
        )}
      </PageLoader>
    </section>
  )
}

function LotsPage() {
  const navigate = useNavigate()
  const searchParams = new URLSearchParams(window.location.search)
  const initialItemId = searchParams.get('itemId') || ''
  const [status, setStatus] = useState('')
  const [itemId, setItemId] = useState(initialItemId)
  const [page, setPage] = useState(0)
  const [data, setData] = useState({ content: [], totalPages: 0 })
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const fetchLots = useCallback(() => {
    setLoading(true)
    const params = { status, page, size: 12 }
    if (itemId) params.itemId = itemId
    api.listLots(params)
      .then(res => {
        setData(res)
        setError('')
      })
      .catch(err => setError(err.message))
      .finally(() => setLoading(false))
  }, [status, itemId, page])

  useEffect(() => {
    fetchLots()
  }, [fetchLots])

  const handleStatusChange = (value) => {
    setStatus(value)
    setPage(0)
  }

  const handleItemChange = (value) => {
    setItemId(value)
    setPage(0)
  }

  return (
    <section>
      <div className="page-heading">
        <div>
          <h2>Публичные лоты</h2>
          <p className="muted">Все активные продажи сообщества</p>
        </div>
      </div>
      <div className="filters-bar">
        <select value={status} onChange={e => handleStatusChange(e.target.value)}>
          <option value="">Любой статус</option>
          {LOT_STATUSES.map(st => <option key={st} value={st}>{normalizeLabel(st)}</option>)}
        </select>
        <input
          placeholder="ID предмета"
          value={itemId}
          onChange={e => handleItemChange(e.target.value.replace(/\D/g, ''))}
        />
      </div>
      <PageLoader loading={loading} error={error}>
        {data?.content?.length ? (
          <>
            <div className="items-grid">
              {data.content.map(lot => (
                <div className="card item-card" key={lot.id}>
                  <div className="page-heading">
                    <h3>{lot.title}</h3>
                    <StatusBadge status={lot.status} />
                  </div>
                  <p className="muted">{lot.itemName} · Продавец {lot.sellerUsername}</p>
                  <p>{lot.description?.slice(0, 120)}{lot.description?.length > 120 ? '…' : ''}</p>
                  <strong>{formatPrice(lot.price)}</strong>
                  <button className="link-btn" onClick={() => navigate(`/lots/${lot.id}`)}>Открыть</button>
                </div>
              ))}
            </div>
            <Pagination page={data.number ?? page} totalPages={data.totalPages ?? 0} onChange={setPage} />
          </>
        ) : (
          <div className="empty-state">Лоты не найдены</div>
        )}
      </PageLoader>
    </section>
  )
}

function LotDetailsPage() {
  const { id } = useParams()
  const [lot, setLot] = useState(null)
  const [bids, setBids] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    setLoading(true)
    Promise.all([api.getLot(id), api.listBids(id)])
      .then(([lotRes, bidsRes]) => {
        setLot(lotRes)
        setBids(bidsRes?.content ?? [])
        setError('')
      })
      .catch(err => setError(err.message))
      .finally(() => setLoading(false))
  }, [id])

  if (!id) return <div className="empty-state">Лот не найден</div>

  return (
    <PageLoader loading={loading} error={error}>
      {!lot ? (
        <div className="empty-state">Лот отсутствует</div>
      ) : (
        <section className="card">
          <div className="page-heading">
            <h2>{lot.title}</h2>
            <StatusBadge status={lot.status} />
          </div>
          <p className="muted">Продавец: {lot.sellerUsername} · Предмет: {lot.itemName}</p>
          <p>{lot.description}</p>
          <div className="form-row">
            <strong>{formatPrice(lot.price)}</strong>
            {lot.maxBidAmount && <span className="chip">Ставка: {formatPrice(lot.maxBidAmount)}</span>}
          </div>
          <h3 className="section-title">История ставок</h3>
          {bids.length === 0 ? (
            <div className="empty-state">Ставок нет</div>
          ) : (
            <div className="table-wrapper">
              <table className="table table--dense">
                <thead>
                  <tr>
                    <th>Пользователь</th>
                    <th>Сумма</th>
                    <th>Время</th>
                  </tr>
                </thead>
                <tbody>
                  {bids.map(bid => (
                    <tr key={bid.id}>
                      <td>{bid.username ?? bid.userId}</td>
                      <td>{formatPrice(bid.amount)}</td>
                      <td>{new Date(bid.createdAt).toLocaleString('ru-RU')}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      )}
    </PageLoader>
  )
}

function MyLotsPage() {
  const { user } = useAuth()
  const [status, setStatus] = useState('')
  const [page, setPage] = useState(0)
  const [data, setData] = useState({ content: [], totalPages: 0, number: 0 })
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let isActive = true
    if (!user) {
      setLoading(false)
      return
    }
    setLoading(true)
    setError('')
    api.myLots({ status, page, size: 10 })
      .then(res => {
        if (!isActive) return
        setData(res)
      })
      .catch(err => {
        if (!isActive) return
        setError(err.message)
      })
      .finally(() => {
        if (!isActive) return
        setLoading(false)
      })
    return () => { isActive = false }
  }, [user, status, page])

  return (
    <section>
      <div className="page-heading">
        <div>
          <h2>Мои лоты</h2>
          <p className="muted">Отслеживайте статусы без необходимости брать телефон</p>
        </div>
      </div>
      <div className="filters-bar">
        <select value={status} onChange={e => { setStatus(e.target.value); setPage(0) }}>
          <option value="">Всё</option>
          {LOT_STATUSES.map(st => <option key={st} value={st}>{normalizeLabel(st)}</option>)}
        </select>
      </div>
      <PageLoader loading={loading} error={error}>
        {data?.content?.length ? (
          <>
            <div className="table-wrapper">
              <table className="table">
                <thead>
                  <tr>
                    <th>Лот</th>
                    <th>Предмет</th>
                    <th>Статус</th>
                    <th>Цена</th>
                    <th>Создан</th>
                  </tr>
                </thead>
                <tbody>
                  {data.content.map(lot => (
                    <tr key={lot.id}>
                      <td>{lot.title}</td>
                      <td>{lot.itemName}</td>
                      <td><StatusBadge status={lot.status} /></td>
                      <td>{formatPrice(lot.price)}</td>
                      <td>{new Date(lot.createdAt).toLocaleString('ru-RU')}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <Pagination page={data.number ?? page} totalPages={data.totalPages ?? 0} onChange={setPage} />
          </>
        ) : (
          <div className="empty-state">Лоты отсутствуют</div>
        )}
      </PageLoader>
    </section>
  )
}

function LoginPage() {
  const { user } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const from = location.state?.from?.pathname ?? '/'

  useEffect(() => {
    if (user) navigate(from, { replace: true })
  }, [user, from, navigate])

  const handleSuccess = () => navigate(from, { replace: true })

  return (
    <section className="auth-panel card">
      <LoginForm onSuccess={handleSuccess} />
    </section>
  )
}

function SupportHub() {
  const [tab, setTab] = useState('tickets')
  return (
    <section>
      <div className="page-heading">
        <div>
          <h2>Центр поддержки</h2>
          <p className="muted">Жалобы пользователей, модерация лотов и работа с аккаунтами</p>
        </div>
      </div>
      <div className="tab-bar">
        {['tickets', 'lots', 'users'].map(value => (
          <button
            key={value}
            className={`tab-button ${tab === value ? 'active' : ''}`}
            onClick={() => setTab(value)}
          >
            {value === 'tickets' && 'Жалобы'}
            {value === 'lots' && 'Лоты'}
            {value === 'users' && 'Пользователи'}
          </button>
        ))}
      </div>
      <SupportHighlights />
      {tab === 'tickets' && <SupportTicketsSection />}
      {tab === 'lots' && <SupportLotsSection />}
      {tab === 'users' && <SupportUsersSection />}
    </section>
  )
}

function SupportHighlights() {
  const [metrics, setMetrics] = useState({ tickets: 0, lots: 0, users: 0 })
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    setLoading(true)
    Promise.all([
      api.supportTickets('OPEN', 0, 1),
      api.supportLots({ status: 'ACTIVE', size: 1 }),
      api.supportUsers(0, 1),
    ])
      .then(([tickets, lots, users]) => {
        setMetrics({
          tickets: tickets?.totalElements ?? tickets?.content?.length ?? 0,
          lots: lots?.totalElements ?? lots?.content?.length ?? 0,
          users: users?.totalElements ?? users?.content?.length ?? 0,
        })
        setError('')
      })
      .catch(err => setError(err.message))
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <div className="empty-state">Загрузка модерации...</div>
  if (error) return <div className="empty-state">Ошибка модерации: {error}</div>

  return (
    <div className="cards-grid" style={{ marginBottom: 20 }}>
      <div className="card">
        <div className="muted">Открытых жалоб</div>
        <div className="stat-value">{metrics.tickets}</div>
      </div>
      <div className="card">
        <div className="muted">Активных лотов под контролем</div>
        <div className="stat-value">{metrics.lots}</div>
      </div>
      <div className="card">
        <div className="muted">Пользователей в очереди</div>
        <div className="stat-value">{metrics.users}</div>
      </div>
    </div>
  )
}

function SupportTicketsSection() {
  const [status, setStatus] = useState('')
  const [page, setPage] = useState(0)
  const [data, setData] = useState({ content: [], totalPages: 0 })
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const load = useCallback(() => {
    setLoading(true)
    api.supportTickets(status, page, 10)
      .then(res => {
        setData(res)
        setError('')
      })
      .catch(err => setError(err.message))
      .finally(() => setLoading(false))
  }, [status, page])

  useEffect(() => { load() }, [load])

  const updateStatus = async (id, next) => {
    await api.supportUpdateTicketStatus(id, next)
    load()
  }

  return (
    <>
      <div className="filters-bar">
        <select value={status} onChange={e => { setStatus(e.target.value); setPage(0) }}>
          <option value="">Любой статус</option>
          {TICKET_STATUSES.map(st => <option key={st} value={st}>{normalizeLabel(st)}</option>)}
        </select>
      </div>
      <PageLoader loading={loading} error={error}>
        {data?.content?.length ? (
          <>
            <div className="table-wrapper">
              <table className="table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Автор</th>
                    <th>Описание</th>
                    <th>Статус</th>
                    <th>Действия</th>
                  </tr>
                </thead>
                <tbody>
                  {data.content.map(ticket => (
                    <tr key={ticket.id}>
                      <td>#{ticket.id}</td>
                      <td>{ticket.authorUsername ?? ticket.authorId}</td>
                      <td>{ticket.description}</td>
                      <td><StatusBadge status={ticket.status} /></td>
                      <td className="table-actions">
                        <select value={ticket.status} onChange={e => updateStatus(ticket.id, e.target.value)}>
                          {TICKET_STATUSES.map(st => <option key={st} value={st}>{normalizeLabel(st)}</option>)}
                        </select>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <Pagination page={data.number ?? page} totalPages={data.totalPages ?? 0} onChange={setPage} />
          </>
        ) : (
          <div className="empty-state">Жалоб нет</div>
        )}
      </PageLoader>
    </>
  )
}

function SupportLotsSection() {
  const [sellerId, setSellerId] = useState('')
  const [status, setStatus] = useState('')
  const [page, setPage] = useState(0)
  const [data, setData] = useState({ content: [], totalPages: 0 })
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const load = useCallback(() => {
    setLoading(true)
    const params = { status, page, size: 10 }
    if (sellerId) params.sellerId = sellerId
    api.supportLots(params)
      .then(res => {
        setData(res)
        setError('')
      })
      .catch(err => setError(err.message))
      .finally(() => setLoading(false))
  }, [sellerId, status, page])

  useEffect(() => { load() }, [load])

  const changeStatus = async (id, next) => {
    await api.supportUpdateLotStatus(id, next)
    load()
  }

  return (
    <>
      <div className="filters-bar">
        <input placeholder="ID продавца" value={sellerId} onChange={e => { setSellerId(e.target.value.replace(/\D/g, '')); setPage(0) }} />
        <select value={status} onChange={e => { setStatus(e.target.value); setPage(0) }}>
          <option value="">Статус</option>
          {LOT_STATUSES.map(st => <option key={st} value={st}>{normalizeLabel(st)}</option>)}
        </select>
      </div>
      <PageLoader loading={loading} error={error}>
        {data?.content?.length ? (
          <>
            <div className="table-wrapper">
              <table className="table table--dense">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Лот</th>
                    <th>Продавец</th>
                    <th>Статус</th>
                    <th>Цена</th>
                    <th>Действия</th>
                  </tr>
                </thead>
                <tbody>
                  {data.content.map(lot => (
                    <tr key={lot.id}>
                      <td>#{lot.id}</td>
                      <td>{lot.title}</td>
                      <td>{lot.sellerUsername ?? lot.sellerId}</td>
                      <td><StatusBadge status={lot.status} /></td>
                      <td>{formatPrice(lot.price)}</td>
                      <td className="table-actions">
                        <select value={lot.status} onChange={e => changeStatus(lot.id, e.target.value)}>
                          <option value="RESERVED">Зарезервировать</option>
                          <option value="SOLD">Продано</option>
                          <option value="CANCELLED">Отменить</option>
                        </select>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <Pagination page={data.number ?? page} totalPages={data.totalPages ?? 0} onChange={setPage} />
          </>
        ) : (
          <div className="empty-state">Лоты отсутствуют</div>
        )}
      </PageLoader>
    </>
  )
}

function SupportUsersSection() {
  const [page, setPage] = useState(0)
  const [data, setData] = useState({ content: [], totalPages: 0 })
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [passwordDrafts, setPasswordDrafts] = useState({})

  const load = useCallback(() => {
    setLoading(true)
    api.supportUsers(page, 10)
      .then(res => {
        setData(res)
        setError('')
      })
      .catch(err => setError(err.message))
      .finally(() => setLoading(false))
  }, [page])

  useEffect(() => { load() }, [load])

  const updateRole = async (user, role) => {
    await api.supportUpdateUser(user.id, { username: user.username, email: user.email, role })
    load()
  }

  const resetPassword = async (id) => {
    const next = passwordDrafts[id]
    if (!next) return
    await api.supportResetPassword(id, next)
    setPasswordDrafts(prev => ({ ...prev, [id]: '' }))
  }

  return (
    <PageLoader loading={loading} error={error}>
      {data?.content?.length ? (
        <>
          <div className="table-wrapper">
            <table className="table table--dense">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Логин</th>
                  <th>Email</th>
                  <th>Роль</th>
                  <th>Пароль</th>
                </tr>
              </thead>
              <tbody>
                {data.content.map(user => (
                  <tr key={user.id}>
                    <td>{user.id}</td>
                    <td>{user.username}</td>
                    <td>{user.email}</td>
                    <td>
                      <select value={user.role} onChange={e => updateRole(user, e.target.value)}>
                        {ROLE_OPTIONS.map(role => <option key={role} value={role}>{role}</option>)}
                      </select>
                    </td>
                    <td className="form-row">
                      <input
                        type="password"
                        placeholder="Новый пароль"
                        value={passwordDrafts[user.id] || ''}
                        onChange={e => setPasswordDrafts(prev => ({ ...prev, [user.id]: e.target.value }))}
                      />
                      <button className="link-btn" type="button" onClick={() => resetPassword(user.id)}>Сбросить</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <Pagination page={data.number ?? page} totalPages={data.totalPages ?? 0} onChange={setPage} />
        </>
      ) : (
        <div className="empty-state">Пользователи не найдены</div>
      )}
    </PageLoader>
  )
}

function AdminHub() {
  const [tab, setTab] = useState('overview')
  return (
    <section>
      <div className="page-heading">
        <div>
          <h2>Панель администратора</h2>
          <p className="muted">Полный контроль за каталогом, ролями и жалобами</p>
        </div>
      </div>
      <div className="tab-bar">
        {['overview', 'items', 'users', 'tickets'].map(value => (
          <button
            key={value}
            className={`tab-button ${tab === value ? 'active' : ''}`}
            onClick={() => setTab(value)}
          >
            {value === 'overview' && 'Обзор'}
            {value === 'items' && 'Каталог'}
            {value === 'users' && 'Пользователи'}
            {value === 'tickets' && 'Жалобы'}
          </button>
        ))}
      </div>
      {tab === 'overview' && <AdminOverview />}
      {tab === 'items' && <AdminItemsManager />}
      {tab === 'users' && <AdminUsers />}
      {tab === 'tickets' && <AdminTickets />}
    </section>
  )
}

function AdminOverview() {
  const [stats, setStats] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    api.adminStats()
      .then(setStats)
      .catch(err => setError(err.message))
  }, [])

  if (error) return <div className="empty-state">Ошибка: {error}</div>
  if (!stats) return <div className="empty-state">Загрузка…</div>

  return (
    <div className="cards-grid">
      <div className="card">
        <div className="muted">Пользователей</div>
        <div className="stat-value">{stats.users}</div>
      </div>
      <div className="card">
        <div className="muted">Каталог</div>
        <div className="stat-value">{stats.items}</div>
      </div>
      <div className="card">
        <div className="muted">Лотов</div>
        <div className="stat-value">{stats.lots}</div>
      </div>
    </div>
  )
}

function AdminItemsManager() {
  const { categories, rarities } = useItemFilterOptions()
  const selectableCategories = useMemo(() => categories.filter(opt => opt.value), [categories])
  const selectableRarities = useMemo(() => rarities.filter(opt => opt.value), [rarities])
  const emptyItem = { name: '', slug: '', category: selectableCategories[0]?.value ?? '', rarity: selectableRarities[0]?.value ?? '', description: '', imageThumb: '', imageMedium: '' }
  const [items, setItems] = useState([])
  const [selectedId, setSelectedId] = useState(null)
  const [form, setForm] = useState(emptyItem)
  const [error, setError] = useState('')

  const load = useCallback(() => {
    api.adminItems()
      .then(res => {
        setItems(res)
        setError('')
      })
      .catch(err => setError(err.message))
  }, [])

  useEffect(() => { load() }, [load])

  useEffect(() => {
    if (!form.category && selectableCategories.length) {
      setForm(prev => ({ ...prev, category: selectableCategories[0].value }))
    }
  }, [selectableCategories])

  useEffect(() => {
    if (!form.rarity && selectableRarities.length) {
      setForm(prev => ({ ...prev, rarity: selectableRarities[0].value }))
    }
  }, [selectableRarities])

  const selectItem = (item) => {
    setSelectedId(item?.id ?? null)
    setForm(item ? {
      name: item.name ?? '',
      slug: item.slug ?? '',
      category: item.category ?? '',
      rarity: item.rarity ?? '',
      description: item.description ?? '',
      imageThumb: item.imageThumb ?? '',
      imageMedium: item.imageMedium ?? '',
    } : emptyItem)
  }

  const handleChange = (field, value) => {
    setForm(prev => ({ ...prev, [field]: value }))
  }

  const handleFileUpload = async (field, file) => {
    if (!file) return
    const reader = new FileReader()
    reader.onload = () => {
      const result = reader.result || ''
      const base64 = typeof result === 'string' ? result.split(',').pop() : ''
      if (base64) {
        handleChange(field, base64)
      }
    }
    reader.readAsDataURL(file)
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (selectedId) await api.adminUpdateItem(selectedId, form)
    else await api.adminCreateItem(form)
    selectItem(null)
    load()
  }

  const handleDelete = async (id) => {
    if (!window.confirm('Удалить предмет?')) return
    await api.adminDeleteItem(id)
    if (selectedId === id) selectItem(null)
    load()
  }

  return (
    <div className="panel-grid">
      <div className="card">
        <h3>Список</h3>
        {error && <div className="empty-state">Ошибка: {error}</div>}
        <div className="side-stack">
          {items.map(item => (
            <button
              key={item.id}
              className="link-btn"
              style={{ justifyContent: 'space-between', display: 'flex' }}
              onClick={() => selectItem(item)}
            >
              <span>{item.name}</span>
              <span className="muted">{item.category}</span>
            </button>
          ))}
        </div>
      </div>
      <div className="card">
        <h3>{selectedId ? 'Редактировать' : 'Создать'} предмет</h3>
        <form className="form-stack" onSubmit={handleSubmit}>
          <input placeholder="Название" value={form.name} onChange={e => handleChange('name', e.target.value)} required />
          <input placeholder="Slug" value={form.slug} onChange={e => handleChange('slug', e.target.value)} required />
          {selectableCategories.length ? (
            <select value={form.category} onChange={e => handleChange('category', e.target.value)} required>
              <option value="">Выберите категорию</option>
              {selectableCategories.map(opt => <option key={opt.value} value={opt.value}>{opt.label}</option>)}
            </select>
          ) : (
            <input placeholder="Категория" value={form.category} onChange={e => handleChange('category', e.target.value)} required />
          )}
          {selectableRarities.length ? (
            <select value={form.rarity} onChange={e => handleChange('rarity', e.target.value)} required>
              <option value="">Выберите редкость</option>
              {selectableRarities.map(opt => <option key={opt.value} value={opt.value}>{opt.label}</option>)}
            </select>
          ) : (
            <input placeholder="Редкость" value={form.rarity} onChange={e => handleChange('rarity', e.target.value)} required />
          )}
          <textarea placeholder="Описание" value={form.description} onChange={e => handleChange('description', e.target.value)} rows={4} />
          <label className="upload-field">
            <span>Мини-изображение</span>
            <input type="file" accept="image/*" onChange={e => handleFileUpload('imageThumb', e.target.files?.[0])} />
            {form.imageThumb && (
              <div className="image-preview">
                <img src={`data:image/png;base64,${form.imageThumb}`} alt="thumb preview" />
                <button className="link-btn" type="button" onClick={() => handleChange('imageThumb', '')}>Очистить</button>
              </div>
            )}
          </label>
          <label className="upload-field">
            <span>Основное изображение</span>
            <input type="file" accept="image/*" onChange={e => handleFileUpload('imageMedium', e.target.files?.[0])} />
            {form.imageMedium && (
              <div className="image-preview">
                <img src={`data:image/png;base64,${form.imageMedium}`} alt="medium preview" />
                <button className="link-btn" type="button" onClick={() => handleChange('imageMedium', '')}>Очистить</button>
              </div>
            )}
          </label>
          <div className="form-row">
            <button className="button button--primary" type="submit">{selectedId ? 'Сохранить' : 'Создать'}</button>
            <button className="button button--ghost" type="button" onClick={() => selectItem(null)}>Очистить</button>
            {selectedId && (
              <button className="link-btn" type="button" onClick={() => handleDelete(selectedId)}>Удалить</button>
            )}
          </div>
        </form>
      </div>
    </div>
  )
}

function AdminUsers() {
  const [users, setUsers] = useState([])

  const load = useCallback(() => {
    api.adminUsers().then(setUsers)
  }, [])

  useEffect(() => { load() }, [load])

  const updateRole = async (id, role) => {
    await api.adminSetRole(id, role)
    load()
  }

  const toggleEnabled = async (id, enabled) => {
    await api.adminSetEnabled(id, enabled)
    load()
  }

  return (
    <div className="table-wrapper">
      <table className="table table--dense">
        <thead>
          <tr>
            <th>ID</th>
            <th>Логин</th>
            <th>Роль</th>
            <th>Статус</th>
          </tr>
        </thead>
        <tbody>
          {users.map(user => (
            <tr key={user.id}>
              <td>{user.id}</td>
              <td>{user.username}</td>
              <td>
                <select value={user.role} onChange={e => updateRole(user.id, e.target.value)}>
                  {ROLE_OPTIONS.map(role => <option key={role} value={role}>{role}</option>)}
                </select>
              </td>
              <td>
                <label className="form-row" style={{ gap: 8 }}>
                  <input type="checkbox" checked={user.enabled} onChange={e => toggleEnabled(user.id, e.target.checked)} />
                  {user.enabled ? 'Активен' : 'Заблокирован'}
                </label>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

function AdminTickets() {
  const [status, setStatus] = useState('')
  const [page, setPage] = useState(0)
  const [data, setData] = useState({ content: [], totalPages: 0 })
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const load = useCallback(() => {
    setLoading(true)
    api.adminTickets(status, page, 10)
      .then(res => {
        setData(res)
        setError('')
      })
      .catch(err => setError(err.message))
      .finally(() => setLoading(false))
  }, [status, page])

  useEffect(() => { load() }, [load])

  const updateStatus = async (id, next) => {
    await api.adminSetTicketStatus(id, next)
    load()
  }

  return (
    <>
      <div className="filters-bar">
        <select value={status} onChange={e => { setStatus(e.target.value); setPage(0) }}>
          <option value="">Все</option>
          {TICKET_STATUSES.map(st => <option key={st} value={st}>{normalizeLabel(st)}</option>)}
        </select>
      </div>
      <PageLoader loading={loading} error={error}>
        {data?.content?.length ? (
          <>
            <div className="table-wrapper">
              <table className="table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Автор</th>
                    <th>Тип</th>
                    <th>Статус</th>
                    <th>Описание</th>
                    <th>Действия</th>
                  </tr>
                </thead>
                <tbody>
                  {data.content.map(ticket => (
                    <tr key={ticket.id}>
                      <td>{ticket.id}</td>
                      <td>{ticket.authorUsername ?? ticket.authorId}</td>
                      <td>{ticket.type}</td>
                      <td><StatusBadge status={ticket.status} /></td>
                      <td>{ticket.description}</td>
                      <td>
                        <select value={ticket.status} onChange={e => updateStatus(ticket.id, e.target.value)}>
                          {TICKET_STATUSES.map(st => <option key={st} value={st}>{normalizeLabel(st)}</option>)}
                        </select>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <Pagination page={data.number ?? page} totalPages={data.totalPages ?? 0} onChange={setPage} />
          </>
        ) : (
          <div className="empty-state">Жалоб нет</div>
        )}
      </PageLoader>
    </>
  )
}

function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<HomePage />} />
      <Route path="/items" element={<ItemsPage />} />
      <Route path="/lots" element={<LotsPage />} />
      <Route path="/lots/:id" element={<LotDetailsPage />} />
      <Route path="/my-lots" element={<RequireAuth><MyLotsPage /></RequireAuth>} />
      <Route path="/support" element={<RequireAuth roles={['SUPPORT', 'ADMIN']}><SupportHub /></RequireAuth>} />
      <Route path="/admin" element={<RequireAuth roles={['ADMIN']}><AdminHub /></RequireAuth>} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Layout>
          <AppRoutes />
        </Layout>
      </AuthProvider>
    </BrowserRouter>
  )
}

createRoot(document.getElementById('root')).render(<App />)
