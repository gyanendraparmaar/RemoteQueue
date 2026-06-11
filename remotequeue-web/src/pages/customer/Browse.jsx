import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { motion } from 'framer-motion';
import { Search, MapPin, Star, Users, Clock, Map, List } from 'lucide-react';
import client from '../../api/client';
import MapView from '../../components/MapView';

const businessTypes = ['All', 'RESTAURANT', 'CLINIC', 'SALON', 'BANK', 'PHARMACY', 'GOVERNMENT'];

export default function Browse() {
  const [businesses, setBusinesses] = useState([]);
  const [search, setSearch] = useState('');
  const [type, setType] = useState('All');
  const [loading, setLoading] = useState(true);
  const [view, setView] = useState('list');

  useEffect(() => { fetchBusinesses(); }, [type]);

  const fetchBusinesses = async () => {
    setLoading(true);
    try {
      const params = { size: 30 };
      if (type !== 'All') params.type = type;
      if (search.trim()) params.city = search.trim();
      const { data } = await client.get('/api/businesses/browse', { params });
      setBusinesses(data.data?.content || []);
    } catch { /* fallback */ }
    setLoading(false);
  };

  const handleSearch = (e) => { e.preventDefault(); fetchBusinesses(); };

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6">
      <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }}>
        <h1 className="page-title">Browse Queues</h1>
        <p className="page-subtitle">Find businesses near you and join their queue remotely.</p>
      </motion.div>

      <div className="mt-6 flex flex-col gap-4 sm:flex-row sm:items-center">
        <form onSubmit={handleSearch} className="relative flex-1">
          <Search size={18} className="absolute left-3.5 top-1/2 -translate-y-1/2 text-gray-400" />
          <input type="text" value={search} onChange={e => setSearch(e.target.value)}
            placeholder="Search by city..." className="input-field !pl-10" />
        </form>
        <div className="flex items-center gap-2">
          <div className="flex flex-wrap gap-2">
            {businessTypes.map(t => (
              <button key={t} onClick={() => setType(t)}
                className={`rounded-full px-4 py-2 text-xs font-semibold transition-all duration-200 ${
                  type === t
                    ? 'bg-gradient-to-r from-brand-600 to-brand-500 text-white shadow-lg shadow-brand-500/25'
                    : 'bg-gray-100 text-gray-600 hover:bg-gray-200 dark:bg-surface-800 dark:text-gray-400 dark:hover:bg-surface-700'
                }`}>
                {t === 'All' ? 'All' : t.charAt(0) + t.slice(1).toLowerCase()}
              </button>
            ))}
          </div>
          <div className="hidden sm:flex ml-2 rounded-xl border border-gray-200/80 dark:border-gray-700/50 overflow-hidden">
            <button onClick={() => setView('list')}
              className={`p-2.5 transition-all ${view === 'list' ? 'bg-gradient-to-r from-brand-600 to-brand-500 text-white' : 'bg-white dark:bg-surface-800 text-gray-500 hover:bg-gray-50 dark:hover:bg-surface-700'}`}>
              <List size={16} />
            </button>
            <button onClick={() => setView('map')}
              className={`p-2.5 transition-all ${view === 'map' ? 'bg-gradient-to-r from-brand-600 to-brand-500 text-white' : 'bg-white dark:bg-surface-800 text-gray-500 hover:bg-gray-50 dark:hover:bg-surface-700'}`}>
              <Map size={16} />
            </button>
          </div>
        </div>
      </div>

      {loading ? (
        <div className="mt-20 flex justify-center">
          <div className="h-10 w-10 animate-spin rounded-full border-4 border-brand-200 border-t-brand-600" />
        </div>
      ) : businesses.length === 0 ? (
        <div className="mt-20 text-center text-gray-400">
          <Users size={48} className="mx-auto mb-3 opacity-50" />
          <p className="text-lg font-medium">No businesses found</p>
          <p className="text-sm">Try a different city or category</p>
        </div>
      ) : view === 'map' ? (
        <div className="mt-8">
          <MapView businesses={businesses} />
        </div>
      ) : (
        <div className="mt-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {businesses.map((biz, i) => (
            <motion.div key={biz.id} initial={{ opacity: 0, y: 20 }} animate={{ opacity: 1, y: 0 }}
              transition={{ delay: i * 0.05 }}>
              <Link to={`/business/${biz.id}`}
                className="card group block transition-all hover:shadow-card-hover hover:border-brand-200/60 hover:-translate-y-0.5 dark:hover:border-brand-800/50">
                {biz.imageUrl && (
                  <div className="mb-4 h-40 overflow-hidden rounded-xl bg-gray-100 dark:bg-surface-800">
                    <img src={biz.imageUrl} alt={biz.name} className="h-full w-full object-cover transition-transform duration-300 group-hover:scale-105" />
                  </div>
                )}
                <div className="flex items-start justify-between">
                  <div>
                    <h3 className="text-lg font-bold text-gray-900 dark:text-white group-hover:text-brand-600 dark:group-hover:text-brand-400 transition-colors">{biz.name}</h3>
                    <div className="mt-1 flex items-center gap-2 text-sm text-gray-500 dark:text-gray-400">
                      <MapPin size={14} /> {biz.city || 'Unknown'}
                      <span className="text-gray-300 dark:text-gray-600">|</span>
                      <span className="capitalize">{biz.type?.toLowerCase()}</span>
                    </div>
                  </div>
                  {biz.averageRating > 0 && (
                    <div className="flex items-center gap-1 rounded-lg bg-amber-50 dark:bg-amber-900/30 px-2 py-1 text-sm font-semibold text-amber-700 dark:text-amber-400">
                      <Star size={14} fill="currentColor" /> {biz.averageRating?.toFixed(1)}
                    </div>
                  )}
                </div>
                <div className="mt-4 flex items-center gap-4 border-t border-gray-100 dark:border-gray-800/60 pt-4">
                  <div className="badge-live">
                    <span className="relative flex h-1.5 w-1.5"><span className="absolute inline-flex h-full w-full animate-ping rounded-full bg-emerald-500 opacity-75" /><span className="relative inline-flex h-1.5 w-1.5 rounded-full bg-emerald-600" /></span>
                    {biz.liveQueueCount || 0} in queue
                  </div>
                  {biz.estimatedWaitMinutes > 0 && (
                    <div className="flex items-center gap-1 text-xs font-medium text-gray-500 dark:text-gray-400">
                      <Clock size={12} /> ~{biz.estimatedWaitMinutes} min wait
                    </div>
                  )}
                </div>
              </Link>
            </motion.div>
          ))}
        </div>
      )}
    </div>
  );
}
