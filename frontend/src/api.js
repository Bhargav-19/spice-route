// One place that knows where the API lives. Every fetch in the app goes
// through here, so moving to a real host later is a one-line change.
const BASE = 'http://localhost:8080/api'

async function request(path, options) {
  const response = await fetch(`${BASE}${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  })

  if (!response.ok) {
    // Spring sends a JSON problem detail on validation failures; fall back to
    // the status line when the body is not JSON.
    const problem = await response.json().catch(() => null)
    throw new Error(problem?.message || problem?.detail || `Request failed (${response.status})`)
  }

  return response.status === 204 ? null : response.json()
}

export const getMenu = () => request('/menu')

export const getCategories = () => request('/menu/categories')

export const getActiveOrders = () => request('/orders/active')

export const getCancelledOrderCount = () => request('/orders/cancelled/count')

export const placeOrder = (order) =>
  request('/orders', { method: 'POST', body: JSON.stringify(order) })

export const advanceOrder = (id, status) =>
  request(`/orders/${id}/status/${status}`, { method: 'PATCH' })

/** Cancel a waiting order; the server retains it in order history. */
export const cancelOrder = (id) =>
  request(`/orders/${id}`, { method: 'DELETE' })

/**
 * The kitchen's live feed. EventSource is built into the browser: it opens the
 * connection, parses the wire format, and reconnects if the server restarts.
 */
export function openOrderStream({ onConnected, onPlaced, onUpdated, onCancelled, onError }) {
  const source = new EventSource(`${BASE}/orders/stream`)

  source.addEventListener('connected', () => onConnected?.())
  source.addEventListener('order-placed', (e) => onPlaced?.(JSON.parse(e.data)))
  source.addEventListener('order-updated', (e) => onUpdated?.(JSON.parse(e.data)))
  // The kitchen only needs the id to remove the ticket from its active view.
  source.addEventListener('order-cancelled', (e) => onCancelled?.(Number(e.data)))
  source.onerror = () => onError?.()

  // Handing the caller a close function keeps EventSource out of the component.
  return () => source.close()
}

export const rupees = (value) =>
  `₹${Number(value).toLocaleString('en-IN', { minimumFractionDigits: 0 })}`
