import { useState } from 'react';
import { Outlet } from 'react-router-dom';
import Navbar from './Navbar.jsx';
import Sidebar from './Sidebar.jsx';

/** App shell: sidebar on the left, top navbar and the page content on the right. */
export default function Layout() {
  const [menuOpen, setMenuOpen] = useState(false);

  return (
    <div className="shell">
      <Sidebar open={menuOpen} onNavigate={() => setMenuOpen(false)} />
      {menuOpen && <div className="scrim" onClick={() => setMenuOpen(false)} />}

      <div className="main-col">
        <Navbar onMenuClick={() => setMenuOpen(true)} />
        <main className="container">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
