import { useEffect, useMemo, useState } from 'react'
import { getMenu, placeOrder, rupees } from './api.js'

export default function CustomerView() {
  const [menu, setMenu] = useState([])
  const [loading, setLoading] = useState(true)
  const [category, setCategory] = useState('All')
  const [cart, setCart] = useState({})           // menuItemId -> quantity
  const [customerName, setCustomerName] = useState('Yaswanth')
  const [tableNumber, setTableNumber] = useState(7)
  const [placed, setPlaced] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    getMenu()
      .then(setMenu)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false))
  }, [])

  // Categories come out of the menu itself, already in the order the API sent
  // them, so adding a section to the database adds a chip here for free.
  const categories = useMemo(
    () => ['All', ...new Set(menu.map((item) => item.category))],
    [menu],
  )

  const visible = category === 'All'
    ? menu
    : menu.filter((item) => item.category === category)

  const cartLines = useMemo(
    () => menu
      .filter((item) => cart[item.id] > 0)
      .map((item) => ({ ...item, quantity: cart[item.id] })),
    [menu, cart],
  )

  // Shown for feedback only. The bill that matters is the one the server
  // computes when the order is posted.
  const previewTotal = cartLines.reduce(
    (sum, line) => sum + line.price * line.quantity, 0,
  )
  const itemCount = cartLines.reduce((sum, line) => sum + line.quantity, 0)

  function changeQuantity(id, delta) {
    setCart((current) => {
      const next = (current[id] || 0) + delta
      if (next <= 0) {
        const { [id]: _removed, ...rest } = current
        return rest
      }
      return { ...current, [id]: next }
    })
  }

  async function submit() {
    setError(null)
    try {
      const order = await placeOrder({
        customerName,
        tableNumber: Number(tableNumber),
        items: cartLines.map((line) => ({
          menuItemId: line.id,
          quantity: line.quantity,
        })),
      })
      setPlaced(order)
      setCart({})
    } catch (e) {
      setError(e.message)
    }
  }

  if (loading) return <p className="notice">Loading the menu…</p>

  // A handful of dishes carry the hero strip. Picking by name keeps the strip
  // appetising rather than showing whatever happens to sort first.
  const heroNames = [
    'Chicken Dum Biryani', 'Paneer Tikka', 'Butter Chicken',
    'Gulab Jamun', 'Masala Chai', 'Garlic Naan',
  ]
  const hero = heroNames
    .map((name) => menu.find((item) => item.name === name))
    .filter(Boolean)

  return (
    <>
      <section className="hero">
        <h2 className="wordmark">
          <span>SPICE</span> <em>ROUTE</em>
        </h2>

        <div className="strip">
          {hero.map((item) => (
            <figure key={item.id}>
              <img src={`/dishes/${item.image}`} alt={item.name} />
              <figcaption>{item.name}</figcaption>
            </figure>
          ))}
        </div>
      </section>

      <section className="how">
        <h3>How It Works</h3>
        <ol>
          <li>
            <Icon path="M4 6h16M4 12h10M4 18h7" />
            <span>Browse</span>
          </li>
          <li>
            <Icon path="M12 5v14M5 12h14" />
            <span>Add</span>
          </li>
          <li>
            <Icon path="M6 6h15l-1.5 9h-12zM6 6L5 3H2M9 20a1 1 0 100-2 1 1 0 000 2zM18 20a1 1 0 100-2 1 1 0 000 2z" />
            <span>Order</span>
          </li>
          <li>
            <Icon path="M4 7h16v13H4zM4 7l2-3h12l2 3M9 12h6" />
            <span>Kitchen</span>
          </li>
        </ol>
      </section>

    <div className="dine-layout">
      <section>
        <div className="chips">
          {categories.map((name) => (
            <button
              key={name}
              className={name === category ? 'chip active' : 'chip'}
              onClick={() => setCategory(name)}
            >
              {name}
            </button>
          ))}
        </div>

        <div className="menu-grid">
          {visible.map((item) => (
            <article key={item.id} className="dish">
              <div className="shot">
                <span
                  className={item.vegetarian ? 'veg' : 'veg non'}
                  title={item.vegetarian ? 'Vegetarian' : 'Non-vegetarian'}
                />
                <span className="prep">{item.prepMinutes} min</span>

                {/* The emoji sits underneath as a fallback, so a missing or
                    broken photo degrades to something rather than a gap. */}
                <span className="fallback">{item.emoji}</span>
                <img
                  src={`/dishes/${item.image}`}
                  alt={item.name}
                  loading="lazy"
                  onError={(e) => { e.currentTarget.style.display = 'none' }}
                />
              </div>

              <div className="dish-body">
                <h3>{item.name}</h3>
                <p>{item.description}</p>
              </div>

              <div className="dish-meta">
                <span className="price">{rupees(item.price)}</span>
              </div>

              {cart[item.id] ? (
                <div className="stepper">
                  <button onClick={() => changeQuantity(item.id, -1)}>−</button>
                  <span>{cart[item.id]}</span>
                  <button onClick={() => changeQuantity(item.id, 1)}>+</button>
                </div>
              ) : (
                <button className="add" onClick={() => changeQuantity(item.id, 1)}>
                  Add
                </button>
              )}
            </article>
          ))}
        </div>
      </section>

      <aside className="cart">
        <h2>Your order</h2>

        {cartLines.length === 0 && !placed && (
          <p className="empty">Nothing added yet.</p>
        )}

        {placed && (
          <div className="confirm">
            <span className="tick">✓</span>
            <h3>Order #{placed.id} sent to the kitchen</h3>
            <p>{placed.itemCount} items · {rupees(placed.total)}</p>
            <p className="muted">Table {placed.tableNumber} · {placed.status}</p>
            <button className="ghost" onClick={() => setPlaced(null)}>
              Order more
            </button>
          </div>
        )}

        {cartLines.length > 0 && (
          <>
            <ul className="cart-lines">
              {cartLines.map((line) => (
                <li key={line.id}>
                  <span className="qty">{line.quantity}×</span>
                  <span className="what">{line.emoji} {line.name}</span>
                  <span className="amount">{rupees(line.price * line.quantity)}</span>
                </li>
              ))}
            </ul>

            <div className="total-row">
              <span>Total ({itemCount} items)</span>
              <strong>{rupees(previewTotal)}</strong>
            </div>

            <label>
              Name
              <input
                value={customerName}
                onChange={(e) => setCustomerName(e.target.value)}
              />
            </label>

            <label>
              Table
              <input
                type="number"
                min="1"
                value={tableNumber}
                onChange={(e) => setTableNumber(e.target.value)}
              />
            </label>

            <button className="place" onClick={submit}>
              Place order · {rupees(previewTotal)}
            </button>
          </>
        )}

        {error && <p className="error">{error}</p>}
      </aside>
    </div>
    </>
  )
}

/** A stroked line icon, sized and coloured by the surrounding CSS. */
function Icon({ path }) {
  return (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"
         strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round">
      <path d={path} />
    </svg>
  )
}
