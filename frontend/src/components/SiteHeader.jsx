export default function SiteHeader({ user, activeView, onNavigate, onLogout }) {
  return (
    <header className="topbar">
      <button className="brand" type="button" onClick={() => onNavigate("discover")}>
        <span className="brand-mark">P+</span>
        <span>PharmaConnect</span>
      </button>
      <nav aria-label="Main navigation">
        {user ? (
          <>
            {user.role === "PHARMACY_OWNER" && <>
              <NavButton view="discover" activeView={activeView} onNavigate={onNavigate}>Find medicines</NavButton>
              <NavButton view="orders" activeView={activeView} onNavigate={onNavigate}>My orders</NavButton>
            </>}
            {user.role === "WHOLESALER" && <>
              <NavButton view="dashboard" activeView={activeView} onNavigate={onNavigate}>My inventory</NavButton>
              <NavButton view="orders" activeView={activeView} onNavigate={onNavigate}>Order requests</NavButton>
            </>}
            {user.role === "ADMINISTRATOR" && <NavButton view="admin" activeView={activeView} onNavigate={onNavigate}>Verification desk</NavButton>}
            <NavButton view="settings" activeView={activeView} onNavigate={onNavigate}>Settings</NavButton>
            <button type="button" onClick={onLogout}>Log out</button>
          </>
        ) : (
          <>
            <NavButton view="discover" activeView={activeView} onNavigate={onNavigate}>Discover</NavButton>
            <NavButton view="login" activeView={activeView} onNavigate={onNavigate}>Log in</NavButton>
            <button className="nav-register" type="button" onClick={() => onNavigate("register")}>Register</button>
          </>
        )}
      </nav>
    </header>
  );
}

function NavButton({ view, activeView, onNavigate, children }) {
  const active = activeView === view;
  return (
    <button
      type="button"
      className={active ? "nav-link is-active" : "nav-link"}
      aria-current={active ? "page" : undefined}
      onClick={() => onNavigate(view)}
    >
      {children}
    </button>
  );
}
