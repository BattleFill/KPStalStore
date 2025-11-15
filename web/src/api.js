const API_URL = 'http://localhost:8080';

function getToken() {
  return localStorage.getItem('stalstore_token');
}

function setToken(token) {
  if (token) localStorage.setItem('stalstore_token', token);
  else localStorage.removeItem('stalstore_token');
}

async function http(path, options = {}) {
  const token = getToken();
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
  if (token) headers.Authorization = `Bearer ${token}`;
  const res = await fetch(API_URL + path, {
    headers,
    ...options,
  });
  if (!res.ok) {
    const msg = await res.text();
    throw new Error(msg || `HTTP ${res.status}`);
  }
  const ct = res.headers.get('content-type') || '';
  if (ct.includes('application/json')) return res.json();
  return res.text();
}

export const api = {
  // Auth
  register: (email, username, password) =>
    http('/auth/register', { method: 'POST', body: JSON.stringify({ email, username, password }) }),
  login: async (login, password) => {
    const res = await http('/auth/login', { method: 'POST', body: JSON.stringify({ login, password }) });
    if (res.accessToken) setToken(res.accessToken);
    return res;
  },
  logout: () => setToken(null),
  // Items & Lots
  listItems: (params = {}) => {
    const query = new URLSearchParams()
    if (params.q) query.append('q', params.q)
    if (params.category) query.append('category', params.category)
    if (params.rarity) query.append('rarity', params.rarity)
    query.append('page', params.page ?? 0)
    query.append('size', params.size ?? 20)
    return http(`/api/items?${query.toString()}`)
  },
  getItem: (id) => http(`/api/items/${id}`),
  listCategoryOptions: () => http('/api/item-categories'),
  listLots: (params = {}) => {
    const query = new URLSearchParams()
    if (params.status) query.append('status', params.status)
    if (params.itemId) query.append('itemId', params.itemId)
    query.append('page', params.page ?? 0)
    query.append('size', params.size ?? 20)
    return http(`/api/lots?${query.toString()}`)
  },
  myLots: (params = {}) => {
    const query = new URLSearchParams()
    if (params.status) query.append('status', params.status)
    query.append('page', params.page ?? 0)
    query.append('size', params.size ?? 20)
    return http(`/api/lots/mine?${query.toString()}`)
  },
  getLot: (id) => http(`/api/lots/${id}`),
  createLot: (lot) =>
    http(`/api/lots`, { method: 'POST', body: JSON.stringify(lot) }),
  // Bids
  listBids: (lotId, page = 0, size = 20) =>
    http(`/api/lots/${lotId}/bids?page=${page}&size=${size}`),
  placeBid: (lotId, userId, amount) =>
    http(`/api/lots/${lotId}/bids?userId=${userId}&amount=${amount}`, { method: 'POST' }),
  // User profile/statistics
  getUserStats: () => http('/api/users/profile/stats'),
  // Support tooling
  supportUsers: (page = 0, size = 20) =>
    http(`/support/users?page=${page}&size=${size}`),
  supportUpdateUser: (id, payload) =>
    http(`/support/users/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  supportResetPassword: (id, password) =>
    http(`/support/users/${id}/password`, { method: 'POST', body: JSON.stringify({ newPassword: password }) }),
  supportLots: (params = {}) => {
    const qs = new URLSearchParams()
    if (params.sellerId) qs.append('sellerId', params.sellerId)
    if (params.status) qs.append('status', params.status)
    if (params.page != null) qs.append('page', params.page)
    if (params.size != null) qs.append('size', params.size)
    const suffix = qs.toString()
    return http(`/support/lots${suffix ? `?${suffix}` : ''}`)
  },
  supportUpdateLotStatus: (id, status) =>
    http(`/support/lots/${id}/status?status=${encodeURIComponent(status)}`, { method: 'POST' }),
  supportTickets: (status = '', page = 0, size = 20) =>
    http(`/support/tickets?status=${encodeURIComponent(status)}&page=${page}&size=${size}`),
  supportUpdateTicketStatus: (id, status) =>
    http(`/support/tickets/${id}/status?status=${encodeURIComponent(status)}`, { method: 'POST' }),
  supportStartDialog: (supportId, userId) =>
    http(`/api/chats/dialogs?userAId=${supportId}&userBId=${userId}`, { method: 'POST' }),
  supportSendMessage: (dialogId, senderId, payload) =>
    http(`/api/chats/dialogs/${dialogId}/messages?senderId=${senderId}`, {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  // Admin
  adminStats: () => http('/admin/stats'),
  adminItems: () => http('/admin/items'),
  adminCreateItem: (payload) =>
    http('/admin/items', { method: 'POST', body: JSON.stringify(payload) }),
  adminUpdateItem: (id, payload) =>
    http(`/admin/items/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  adminDeleteItem: (id) => http(`/admin/items/${id}`, { method: 'DELETE' }),
  adminUsers: () => http('/admin/users'),
  adminSetRole: (id, role) =>
    http(`/admin/users/${id}/role`, { method: 'POST', body: JSON.stringify({ role }) }),
  adminSetEnabled: (id, enabled) =>
    http(`/admin/users/${id}/enable?enabled=${enabled}`, { method: 'POST' }),
  adminTickets: (status = '', page = 0, size = 20) =>
    http(`/admin/tickets?status=${encodeURIComponent(status)}&page=${page}&size=${size}`),
  adminSetTicketStatus: (id, status) =>
    http(`/admin/tickets/${id}/status?status=${encodeURIComponent(status)}`, { method: 'POST' }),
  adminCategoryOptions: () => http('/admin/item-categories'),
  adminCreateCategoryOption: (payload) =>
    http('/admin/item-categories', { method: 'POST', body: JSON.stringify(payload) }),
  adminUpdateCategoryOption: (id, payload) =>
    http(`/admin/item-categories/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  adminDeleteCategoryOption: (id) =>
    http(`/admin/item-categories/${id}`, { method: 'DELETE' }),
  // Tickets (user facing)
  createTicket: (authorId, payload) =>
    http(`/api/tickets?authorId=${authorId}`, { method: 'POST', body: JSON.stringify(payload) }),
};

export { getToken, setToken };
