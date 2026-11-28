import { useState } from 'react'
import CustomerView from './CustomerView.jsx'
import KitchenView from './KitchenView.jsx'

export default function App() {
  const [view, setView] = useState('dine')

  return (
    <div className="app">
      <header className="topbar">
        <div className="brand">
          <span className="brand-mark">🌶️</span>
          <div>
            <h1>Spice Route</h1>
            <p>Table service · Hyderabad</p>
          </div>
        </div>

        <nav className="tabs">
          <button
            className={view === 'dine' ? 'tab active' : 'tab'}
            onClick={() => setView('dine')}
          >
            Dine-in
          </button>
          <button
            className={view === 'kitchen' ? 'tab active' : 'tab'}
            onClick={() => setView('kitchen')}
          >
            Kitchen
          </button>
        </nav>
      </header>

      <main>
        {view === 'dine' ? <CustomerView /> : <KitchenView />}
      </main>
    </div>
  )
}
