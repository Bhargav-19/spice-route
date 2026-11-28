import { useEffect, useState } from 'react'
import { getActiveOrders, advanceOrder, cancelOrder, openOrderStream, rupees } from './api.js'

const COLUMNS = [
  { status: 'PLACED', label: 'New', next: 'COOKING', action: 'Start cooking' },
  { status: 'COOKING', label: 'Cooking', next: 'READY', action: 'Mark ready' },
  { status: 'READY', label: 'Ready to serve', next: 'SERVED', action: 'Served' },
]

/** Minutes since the order was placed, and how worried the kitchen should be. */
function age(placedAt, now) {
  const minutes = Math.max(0, Math.floor((now - new Date(placedAt).getTime()) / 60000))
  const level = minutes >= 20 ? 'late' : minutes >= 10 ? 'warm' : ''
  return { label: minutes < 1 ? 'just now' : `${minutes} min`, level }
}

export default function KitchenView() {
  const [orders, setOrders] = useState([])
  const [live, setLive] = useState(false)
  const [flash, setFlash] = useState(null)   // id of the ticket that just arrived
  const [now, setNow] = useState(Date.now())

  // One timer for the whole board rather than one per ticket.
  useEffect(() => {
    const handle = setInterval(() => setNow(Date.now()), 1000)
    return () => clearInterval(handle)
  }, [])

  useEffect(() => {
    // Two sources of truth on purpose: one fetch for what is already on the
    // board, then the stream for everything that happens from now on.
    getActiveOrders().then(setOrders).catch(() => {})

    const close = openOrderStream({
      onConnected: () => setLive(true),
      onError: () => setLive(false),

      onPlaced: (order) => {
        setOrders((current) => [...current, order])
        setFlash(order.id)
        setTimeout(() => setFlash(null), 2000)
      },

      onUpdated: (order) => {
        setOrders((current) => order.status === 'SERVED'
          ? current.filter((o) => o.id !== order.id)
          : current.map((o) => (o.id === order.id ? order : o)))
      },

      onCancelled: (id) => {
        setOrders((current) => current.filter((o) => o.id !== id))
      },
    })

    // React calls this when the view unmounts -- without it, switching tabs
    // twice would leave two connections open.
    return close
  }, [])

  async function move(order, next) {
    // The SSE event triggered by this call is what actually updates the board,
    // so every open kitchen screen stays in step, not just the one that clicked.
    await advanceOrder(order.id, next).catch(() => {})
  }

  return (
    <div className="kitchen">
      <div className="kitchen-head">
        <h2>Kitchen display</h2>
        <span className={live ? 'live on' : 'live off'}>
          <i /> {live ? 'Live' : 'Disconnected'}
        </span>
      </div>

      <div className="board">
        {COLUMNS.map((column) => {
          const tickets = orders.filter((o) => o.status === column.status)

          return (
            <section key={column.status} className="column">
              <header>
                <h3>{column.label}</h3>
                <span className="count">{tickets.length}</span>
              </header>

              {tickets.length === 0 && <p className="empty">—</p>}

              {tickets.map((order) => (
                <article
                  key={order.id}
                  className={flash === order.id ? 'ticket new' : 'ticket'}
                >
                  <div className="ticket-head">
                    <strong>#{order.id}</strong>
                    {(() => {
                      const { label, level } = age(order.placedAt, now)
                      return <span className={`age ${level}`}>{label}</span>
                    })()}
                  </div>
                  <p className="who">{order.customerName} · Table {order.tableNumber}</p>

                  <ul>
                    {order.lines.map((line) => (
                      <li key={line.id}>
                        <b>{line.quantity}×</b>
                        <span>{line.emoji} {line.name}</span>
                      </li>
                    ))}
                  </ul>

                  <div className="ticket-foot">
                    <span>{rupees(order.total)}</span>
                    <div className="ticket-actions">
                      {/* Only offered while the ticket is still waiting --
                          the same rule the server enforces. */}
                      {order.status === 'PLACED' && (
                        <button
                          className="cancel"
                          onClick={() => cancelOrder(order.id).catch(() => {})}
                        >
                          Cancel
                        </button>
                      )}
                      <button onClick={() => move(order, column.next)}>
                        {column.action}
                      </button>
                    </div>
                  </div>
                </article>
              ))}
            </section>
          )
        })}
      </div>
    </div>
  )
}
