const API_BASE = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '');

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {})
    },
    ...options
  });

  if (response.status === 204) {
    return null;
  }

  const text = await response.text();
  let data = null;

  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = text;
    }
  }

  if (!response.ok) {
    const message = data?.message || data?.error || `Request failed with status ${response.status}`;
    throw new Error(message);
  }

  return data;
}

export const api = {
  getParts: () => request('/api/parts'),
  createPart: (payload) => request('/api/parts', { method: 'POST', body: JSON.stringify(payload) }),
  updatePart: (id, payload) => request(`/api/parts/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  deletePart: (id) => request(`/api/parts/${id}`, { method: 'DELETE' }),
  calculatePrice: (partIds) => request('/api/pricing/calculate', {
    method: 'POST',
    body: JSON.stringify({ partIds })
  })
};
