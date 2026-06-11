import { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import { BarChart3, TrendingUp, Clock, UserX } from 'lucide-react';
import { LineChart, Line, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';
import client from '../../api/client';

const HOURS = Array.from({ length: 24 }, (_, i) => i);
const DAYS = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];

function Heatmap({ peakHours }) {
  const hourMap = {};
  (peakHours || []).forEach(p => { hourMap[p.hour] = (hourMap[p.hour] || 0) + p.count; });
  const maxVal = Math.max(1, ...Object.values(hourMap));

  return (
    <div>
      <div className="flex gap-0.5">
        <div className="w-8" />
        {HOURS.filter((_, i) => i % 3 === 0).map(h => (
          <div key={h} className="flex-1 text-center text-[10px] text-gray-400">{h}:00</div>
        ))}
      </div>
      {DAYS.map((day, di) => (
        <div key={di} className="flex items-center gap-0.5 mt-0.5">
          <div className="w-8 text-[10px] text-gray-500 dark:text-gray-400 text-right pr-1">{day}</div>
          {HOURS.map(h => {
            const val = hourMap[h] || 0;
            const intensity = val / maxVal;
            return (
              <div key={h} className="flex-1 aspect-square rounded-sm transition-colors" title={`${day} ${h}:00 — ${val} customers`}
                style={{
                  backgroundColor: intensity > 0.7 ? '#9333ea' : intensity > 0.4 ? '#c084fc' : intensity > 0.1 ? '#e9d5ff' : 'transparent',
                  opacity: intensity > 0 ? 0.3 + intensity * 0.7 : 0.15,
                  border: '1px solid',
                  borderColor: intensity > 0 ? 'transparent' : 'rgba(156,163,175,0.2)',
                }} />
            );
          })}
        </div>
      ))}
      <div className="mt-3 flex items-center justify-end gap-2 text-[10px] text-gray-400">
        <span>Less</span>
        {[0.1, 0.3, 0.5, 0.7, 1].map((v, i) => (
          <div key={i} className="h-3 w-3 rounded-sm" style={{ backgroundColor: '#9333ea', opacity: 0.3 + v * 0.7 }} />
        ))}
        <span>More</span>
      </div>
    </div>
  );
}

export default function Analytics() {
  const [businesses, setBusinesses] = useState([]);
  const [activeBiz, setActiveBiz] = useState(null);
  const [analytics, setAnalytics] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    client.get('/api/businesses/mine')
      .then(({ data }) => {
        const list = data.data || [];
        setBusinesses(list);
        if (list.length > 0) setActiveBiz(list[0]);
      })
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    if (!activeBiz) return;
    const to = new Date().toISOString().split('T')[0];
    const fromDate = new Date();
    fromDate.setDate(fromDate.getDate() - 30);
    const from = fromDate.toISOString().split('T')[0];

    client.get(`/api/analytics/businesses/${activeBiz.id}`, { params: { from, to } })
      .then(({ data }) => setAnalytics(data.data))
      .catch(() => {});
  }, [activeBiz]);

  if (loading) {
    return (
      <div className="flex h-[60vh] items-center justify-center">
        <div className="h-10 w-10 animate-spin rounded-full border-4 border-brand-200 border-t-brand-600" />
      </div>
    );
  }

  const summaryCards = analytics ? [
    { label: 'Total Served', value: analytics.totalServed, icon: TrendingUp, color: 'text-emerald-600 bg-emerald-50 dark:bg-emerald-900/30 dark:text-emerald-400' },
    { label: 'No-shows', value: analytics.totalNoShows, icon: UserX, color: 'text-red-600 bg-red-50 dark:bg-red-900/30 dark:text-red-400' },
    { label: 'Avg Wait', value: `${Math.round((analytics.avgWaitSeconds || 0) / 60)}m`, icon: Clock, color: 'text-amber-600 bg-amber-50 dark:bg-amber-900/30 dark:text-amber-400' },
    { label: 'Satisfaction', value: analytics.satisfactionScore ? `${analytics.satisfactionScore.toFixed(1)}/5` : 'N/A', icon: BarChart3, color: 'text-brand-600 bg-brand-50 dark:bg-brand-900/30 dark:text-brand-400' },
  ] : [];

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6">
      <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }}>
        <h1 className="page-title">Analytics</h1>
        <p className="page-subtitle">Last 30 days performance overview.</p>
      </motion.div>

      {businesses.length > 1 && (
        <div className="mt-4 flex gap-2">
          {businesses.map(b => (
            <button key={b.id} onClick={() => setActiveBiz(b)}
              className={`rounded-xl px-4 py-2 text-sm font-semibold transition-all duration-200 ${
                activeBiz?.id === b.id ? 'bg-gradient-to-r from-brand-600 to-brand-500 text-white shadow-md' : 'bg-gray-100 text-gray-600 hover:bg-gray-200 dark:bg-surface-800 dark:text-gray-400 dark:hover:bg-surface-700'
              }`}>
              {b.name}
            </button>
          ))}
        </div>
      )}

      {analytics && (
        <>
          <div className="mt-8 grid grid-cols-2 gap-4 lg:grid-cols-4">
            {summaryCards.map((s, i) => (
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

          {analytics.dailyData?.length > 0 && (
            <div className="mt-8 grid gap-6 lg:grid-cols-2">
              <motion.div initial={{ opacity: 0, y: 15 }} animate={{ opacity: 1, y: 0 }}
                transition={{ delay: 0.2 }} className="card">
                <h3 className="mb-4 text-lg font-bold text-gray-900 dark:text-white">Daily Volume</h3>
                <ResponsiveContainer width="100%" height={280}>
                  <BarChart data={analytics.dailyData}>
                    <CartesianGrid strokeDasharray="3 3" stroke="rgba(156,163,175,0.15)" />
                    <XAxis dataKey="date" tick={{ fontSize: 11 }} tickFormatter={d => d.slice(5)} stroke="#9ca3af" />
                    <YAxis tick={{ fontSize: 11 }} stroke="#9ca3af" />
                    <Tooltip contentStyle={{ backgroundColor: 'rgba(17,24,39,0.95)', border: 'none', borderRadius: 12, color: '#fff' }} />
                    <Bar dataKey="served" fill="#9333ea" radius={[4, 4, 0, 0]} name="Served" />
                    <Bar dataKey="noShows" fill="#fca5a5" radius={[4, 4, 0, 0]} name="No-shows" />
                  </BarChart>
                </ResponsiveContainer>
              </motion.div>

              <motion.div initial={{ opacity: 0, y: 15 }} animate={{ opacity: 1, y: 0 }}
                transition={{ delay: 0.3 }} className="card">
                <h3 className="mb-4 text-lg font-bold text-gray-900 dark:text-white">Avg Wait Time Trend</h3>
                <ResponsiveContainer width="100%" height={280}>
                  <LineChart data={analytics.dailyData}>
                    <CartesianGrid strokeDasharray="3 3" stroke="rgba(156,163,175,0.15)" />
                    <XAxis dataKey="date" tick={{ fontSize: 11 }} tickFormatter={d => d.slice(5)} stroke="#9ca3af" />
                    <YAxis tick={{ fontSize: 11 }} tickFormatter={v => `${Math.round(v / 60)}m`} stroke="#9ca3af" />
                    <Tooltip formatter={v => `${Math.round(v / 60)} min`} contentStyle={{ backgroundColor: 'rgba(17,24,39,0.95)', border: 'none', borderRadius: 12, color: '#fff' }} />
                    <Line type="monotone" dataKey="avgWaitSeconds" stroke="url(#lineGrad)" strokeWidth={2.5}
                      dot={{ fill: '#9333ea', r: 3 }} name="Avg Wait" />
                    <defs>
                      <linearGradient id="lineGrad" x1="0" y1="0" x2="1" y2="0">
                        <stop offset="0%" stopColor="#9333ea" />
                        <stop offset="100%" stopColor="#06b6d4" />
                      </linearGradient>
                    </defs>
                  </LineChart>
                </ResponsiveContainer>
              </motion.div>
            </div>
          )}

          {analytics.peakHours?.length > 0 && (
            <motion.div initial={{ opacity: 0, y: 15 }} animate={{ opacity: 1, y: 0 }}
              transition={{ delay: 0.4 }} className="card mt-6">
              <h3 className="mb-4 text-lg font-bold text-gray-900 dark:text-white">Peak Hours Heatmap</h3>
              <p className="mb-4 text-sm text-gray-500 dark:text-gray-400">Busiest times across the week. Darker = more customers.</p>
              <Heatmap peakHours={analytics.peakHours} />
            </motion.div>
          )}

          {analytics.peakHours?.length > 0 && (
            <motion.div initial={{ opacity: 0, y: 15 }} animate={{ opacity: 1, y: 0 }}
              transition={{ delay: 0.5 }} className="card mt-6">
              <h3 className="mb-4 text-lg font-bold text-gray-900 dark:text-white">Hourly Distribution</h3>
              <ResponsiveContainer width="100%" height={240}>
                <BarChart data={analytics.peakHours}>
                  <CartesianGrid strokeDasharray="3 3" stroke="rgba(156,163,175,0.15)" />
                  <XAxis dataKey="hour" tick={{ fontSize: 11 }} tickFormatter={h => `${h}:00`} stroke="#9ca3af" />
                  <YAxis tick={{ fontSize: 11 }} stroke="#9ca3af" />
                  <Tooltip labelFormatter={h => `${h}:00 - ${h + 1}:00`} contentStyle={{ backgroundColor: 'rgba(17,24,39,0.95)', border: 'none', borderRadius: 12, color: '#fff' }} />
                  <Bar dataKey="count" fill="#c084fc" radius={[4, 4, 0, 0]} name="Customers" />
                </BarChart>
              </ResponsiveContainer>
            </motion.div>
          )}
        </>
      )}

      {!analytics && !loading && (
        <div className="mt-20 text-center text-gray-400">
          <BarChart3 size={48} className="mx-auto mb-3 opacity-50" />
          <p className="text-lg font-medium">No analytics data yet</p>
          <p className="text-sm">Data will appear after your first day of operations.</p>
        </div>
      )}
    </div>
  );
}
