import { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { Plus, Users, Clock, CheckCircle, XCircle, Building2, ArrowRight } from 'lucide-react';
import client from '../../api/client';

export default function OwnerDashboard() {
  const navigate = useNavigate();
  const [businesses, setBusinesses] = useState([]);
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [showCreate, setShowCreate] = useState(false);
  const [form, setForm] = useState({ name: '', type: 'RESTAURANT', city: '', address: '', description: '', phone: '' });
  const [creating, setCreating] = useState(false);

  useEffect(() => { loadData(); }, []);

  const loadData = async () => {
    try {
      const { data } = await client.get('/api/businesses/mine');
      setBusinesses(data.data || []);
      if (data.data?.length > 0) {
        const { data: s } = await client.get(`/api/staff/businesses/${data.data[0].id}/today-stats`);
        setStats(s.data);
      }
    } catch { /* handle */ }
    setLoading(false);
  };

  const createBusiness = async (e) => {
    e.preventDefault();
    setCreating(true);
    try {
      await client.post('/api/businesses', form);
      setShowCreate(false);
      loadData();
    } catch (err) {
      alert(err.response?.data?.message || 'Failed');
    }
    setCreating(false);
  };

  const statCards = stats ? [
    { label: 'Waiting Now', value: stats.totalWaiting, icon: Users, color: 'text-blue-600 bg-blue-50 dark:bg-blue-900/30 dark:text-blue-400' },
    { label: 'Served Today', value: stats.totalServed, icon: CheckCircle, color: 'text-emerald-600 bg-emerald-50 dark:bg-emerald-900/30 dark:text-emerald-400' },
    { label: 'Avg Wait', value: `${stats.avgWaitMinutes}m`, icon: Clock, color: 'text-amber-600 bg-amber-50 dark:bg-amber-900/30 dark:text-amber-400' },
    { label: 'No-shows', value: stats.noShows, icon: XCircle, color: 'text-red-600 bg-red-50 dark:bg-red-900/30 dark:text-red-400' },
  ] : [];

  if (loading) {
    return (
      <div className="flex h-[60vh] items-center justify-center">
        <div className="h-10 w-10 animate-spin rounded-full border-4 border-brand-200 border-t-brand-600" />
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6">
      <div className="flex items-center justify-between">
        <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }}>
          <h1 className="page-title">Dashboard</h1>
          <p className="page-subtitle">Overview of your business queues.</p>
        </motion.div>
        <button onClick={() => setShowCreate(true)} className="btn-primary">
          <Plus size={18} /> New Business
        </button>
      </div>

      {stats && (
        <div className="mt-8 grid grid-cols-2 gap-4 lg:grid-cols-4">
          {statCards.map((s, i) => (
            <motion.div key={i} initial={{ opacity: 0, y: 15 }} animate={{ opacity: 1, y: 0 }}
              transition={{ delay: i * 0.08 }} className="card flex items-center gap-4">
              <div className={`flex h-12 w-12 items-center justify-center rounded-xl ${s.color}`}>
                <s.icon size={22} />
              </div>
              <div>
                <div className="text-2xl font-bold text-gray-900 dark:text-white">{s.value}</div>
                <div className="text-xs text-gray-500 dark:text-gray-400">{s.label}</div>
              </div>
            </motion.div>
          ))}
        </div>
      )}

      <div className="mt-10">
        <h2 className="text-xl font-bold text-gray-900 dark:text-white">Your Businesses</h2>
        {businesses.length === 0 ? (
          <div className="mt-8 text-center text-gray-400">
            <Building2 size={48} className="mx-auto mb-3 opacity-50" />
            <p>No businesses yet. Create your first one!</p>
          </div>
        ) : (
          <div className="mt-4 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {businesses.map(biz => (
              <div key={biz.id} className="card group hover:shadow-card-hover transition-all">
                <div className="flex items-start justify-between">
                  <div>
                    <h3 className="text-lg font-bold text-gray-900 dark:text-white">{biz.name}</h3>
                    <p className="text-sm capitalize text-gray-500 dark:text-gray-400">{biz.type?.toLowerCase()} — {biz.city}</p>
                  </div>
                  <span className={`rounded-full px-2.5 py-0.5 text-xs font-semibold ${biz.active ? 'bg-emerald-50 text-emerald-700 dark:bg-emerald-900/30 dark:text-emerald-400' : 'bg-gray-100 text-gray-500 dark:bg-gray-800 dark:text-gray-400'}`}>
                    {biz.active ? 'Active' : 'Paused'}
                  </span>
                </div>
                <div className="mt-4 text-sm text-gray-500 dark:text-gray-400">
                  {biz.counters?.length || 0} counters
                </div>
                <div className="mt-4 flex gap-2 border-t border-gray-100 dark:border-gray-800/60 pt-4">
                  <Link to="/owner/queue" className="btn-secondary !py-2 !px-3 !text-xs flex-1">
                    Manage Queue <ArrowRight size={14} />
                  </Link>
                  <Link to="/owner/analytics" className="btn-secondary !py-2 !px-3 !text-xs flex-1">
                    Analytics
                  </Link>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {showCreate && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-sm p-4">
          <motion.div initial={{ scale: 0.95, opacity: 0 }} animate={{ scale: 1, opacity: 1 }}
            className="w-full max-w-lg rounded-2xl bg-white dark:bg-surface-900 p-8 shadow-2xl">
            <h2 className="text-xl font-bold text-gray-900 dark:text-white">Create Business</h2>
            <form onSubmit={createBusiness} className="mt-6 space-y-4">
              <input required value={form.name} onChange={e => setForm(p => ({ ...p, name: e.target.value }))}
                placeholder="Business name" className="input-field" />
              <select value={form.type} onChange={e => setForm(p => ({ ...p, type: e.target.value }))} className="input-field">
                {['RESTAURANT','CLINIC','SALON','BANK','PHARMACY','GOVERNMENT','SERVICE_CENTER','OTHER'].map(t => (
                  <option key={t} value={t}>{t.charAt(0) + t.slice(1).toLowerCase().replace('_', ' ')}</option>
                ))}
              </select>
              <input value={form.city} onChange={e => setForm(p => ({ ...p, city: e.target.value }))}
                placeholder="City" className="input-field" />
              <input value={form.address} onChange={e => setForm(p => ({ ...p, address: e.target.value }))}
                placeholder="Address" className="input-field" />
              <textarea value={form.description} onChange={e => setForm(p => ({ ...p, description: e.target.value }))}
                placeholder="Description" className="input-field" rows={3} />
              <div className="flex gap-3 pt-2">
                <button type="button" onClick={() => setShowCreate(false)} className="btn-secondary flex-1">Cancel</button>
                <button type="submit" disabled={creating} className="btn-primary flex-1">
                  {creating ? 'Creating...' : 'Create'}
                </button>
              </div>
            </form>
          </motion.div>
        </div>
      )}
    </div>
  );
}
