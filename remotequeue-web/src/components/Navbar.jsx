import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import { motion } from 'framer-motion';
import { LogOut, LayoutDashboard, Search, ListOrdered, Menu, X, Sun, Moon } from 'lucide-react';
import { useState } from 'react';

export default function Navbar() {
  const { user, logout } = useAuth();
  const { dark, toggleTheme } = useTheme();
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);

  const handleLogout = async () => {
    await logout();
    navigate('/');
  };

  const isOwner = user?.role === 'BUSINESS_OWNER';

  const navLink = "rounded-xl px-3.5 py-2 text-sm font-medium text-gray-600 hover:bg-brand-50 hover:text-brand-700 dark:text-gray-400 dark:hover:bg-brand-950/50 dark:hover:text-brand-300 transition-all duration-200 flex items-center gap-1.5";
  const mobileLink = "block rounded-xl px-3.5 py-2.5 text-sm font-medium text-gray-700 dark:text-gray-300 hover:bg-brand-50 dark:hover:bg-brand-950/50 transition-all";

  return (
    <motion.nav
      initial={{ y: -20, opacity: 0 }}
      animate={{ y: 0, opacity: 1 }}
      className="sticky top-0 z-50 border-b border-gray-200/50 bg-white/80 backdrop-blur-2xl dark:border-gray-800/50 dark:bg-surface-950/80"
    >
      <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6">
        <Link to="/" className="flex items-center gap-2.5 group">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-brand-500 to-brand-700 text-white font-bold text-sm shadow-md shadow-brand-500/20 group-hover:shadow-lg group-hover:shadow-brand-500/30 transition-all duration-200">R</div>
          <span className="font-display text-xl font-bold text-gray-900 dark:text-white">Remote<span className="text-brand-500">Queue</span></span>
        </Link>

        <div className="hidden md:flex items-center gap-1">
          <button onClick={toggleTheme} className="rounded-xl p-2.5 text-gray-400 hover:bg-gray-100 hover:text-gray-600 dark:hover:bg-surface-800 dark:hover:text-gray-300 mr-1 transition-all duration-200" title="Toggle dark mode">
            {dark ? <Sun size={18} /> : <Moon size={18} />}
          </button>

          {user ? (
            <>
              {isOwner ? (
                <>
                  <Link to="/owner/dashboard" className={navLink}>
                    <LayoutDashboard size={16} /> Dashboard
                  </Link>
                  <Link to="/owner/queue" className={navLink}>
                    <ListOrdered size={16} /> Queue
                  </Link>
                  <Link to="/owner/analytics" className={navLink}>
                    Analytics
                  </Link>
                </>
              ) : (
                <>
                  <Link to="/browse" className={navLink}>
                    <Search size={16} /> Browse
                  </Link>
                  <Link to="/my-queues" className={navLink}>
                    <ListOrdered size={16} /> My Queues
                  </Link>
                </>
              )}
              <div className="ml-4 flex items-center gap-3 border-l border-gray-200/80 dark:border-gray-700/50 pl-4">
                <div className="flex h-8 w-8 items-center justify-center rounded-full bg-brand-100 text-xs font-bold text-brand-700 dark:bg-brand-900/50 dark:text-brand-300">
                  {user.name?.charAt(0)?.toUpperCase()}
                </div>
                <span className="text-sm font-medium text-gray-700 dark:text-gray-300">{user.name}</span>
                <button onClick={handleLogout} className="rounded-lg p-2 text-gray-400 hover:bg-red-50 hover:text-red-500 dark:hover:bg-red-900/20 transition-all duration-200">
                  <LogOut size={18} />
                </button>
              </div>
            </>
          ) : (
            <div className="flex items-center gap-2">
              <Link to="/login" className="btn-secondary !py-2 !px-5 !text-xs">Log in</Link>
              <Link to="/register" className="btn-primary !py-2 !px-5 !text-xs">Get Started</Link>
            </div>
          )}
        </div>

        <div className="flex items-center gap-2 md:hidden">
          <button onClick={toggleTheme} className="rounded-xl p-2 text-gray-400 hover:bg-gray-100 dark:hover:bg-surface-800 transition-all">
            {dark ? <Sun size={18} /> : <Moon size={18} />}
          </button>
          <button onClick={() => setOpen(!open)} className="p-2 rounded-xl hover:bg-gray-100 dark:hover:bg-surface-800 text-gray-600 dark:text-gray-400 transition-all">
            {open ? <X size={20} /> : <Menu size={20} />}
          </button>
        </div>
      </div>

      {open && (
        <motion.div initial={{ height: 0, opacity: 0 }} animate={{ height: 'auto', opacity: 1 }} className="md:hidden border-t border-gray-200/50 dark:border-gray-800/50 bg-white/95 dark:bg-surface-950/95 backdrop-blur-2xl px-4 py-3 space-y-1">
          {user ? (
            <>
              {isOwner ? (
                <>
                  <Link to="/owner/dashboard" className={mobileLink} onClick={() => setOpen(false)}>Dashboard</Link>
                  <Link to="/owner/queue" className={mobileLink} onClick={() => setOpen(false)}>Queue</Link>
                  <Link to="/owner/analytics" className={mobileLink} onClick={() => setOpen(false)}>Analytics</Link>
                </>
              ) : (
                <>
                  <Link to="/browse" className={mobileLink} onClick={() => setOpen(false)}>Browse</Link>
                  <Link to="/my-queues" className={mobileLink} onClick={() => setOpen(false)}>My Queues</Link>
                </>
              )}
              <button onClick={handleLogout} className="block w-full text-left rounded-xl px-3.5 py-2.5 text-sm font-medium text-red-600 hover:bg-red-50 dark:hover:bg-red-900/20 transition-all">Logout</button>
            </>
          ) : (
            <>
              <Link to="/login" className={mobileLink} onClick={() => setOpen(false)}>Log in</Link>
              <Link to="/register" className="block rounded-xl px-3.5 py-2.5 text-sm font-medium text-brand-600 hover:bg-brand-50 dark:hover:bg-brand-950/50 transition-all" onClick={() => setOpen(false)}>Get Started</Link>
            </>
          )}
        </motion.div>
      )}
    </motion.nav>
  );
}
