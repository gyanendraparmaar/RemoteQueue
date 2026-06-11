import { useState, useEffect, useCallback } from 'react';
import { motion } from 'framer-motion';
import { PhoneCall, CheckCircle, XCircle, Clock, Users, Plus, RefreshCw } from 'lucide-react';
import client from '../../api/client';

export default function QueueManagement() {
  const [businesses, setBusinesses] = useState([]);
  const [activeBiz, setActiveBiz] = useState(null);
  const [liveQueue, setLiveQueue] = useState([]);
  const [loading, setLoading] = useState(true);
  const [counterForm, setCounterForm] = useState({ name: '', avgServiceTimeMinutes: 10, maxCapacity: 50 });
  const [showAddCounter, setShowAddCounter] = useState(false);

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

  const fetchQueue = useCallback(async () => {
    if (!activeBiz) return;
    try {
      const { data } = await client.get(`/api/staff/businesses/${activeBiz.id}/queue`);
      setLiveQueue(data.data || []);
    } catch { /* handle */ }
  }, [activeBiz]);

  useEffect(() => {
    fetchQueue();
    const interval = setInterval(fetchQueue, 5000);
    return () => clearInterval(interval);
  }, [fetchQueue]);

  const callNext = async (counterId) => {
    try {
      await client.post(`/api/staff/businesses/${activeBiz.id}/counters/${counterId}/call-next`);
      fetchQueue();
    } catch (err) {
      alert(err.response?.data?.message || 'Failed');
    }
  };

  const markServed = async (entryId) => {
    try {
      await client.post(`/api/staff/entries/${entryId}/serve`);
      fetchQueue();
    } catch (err) {
      alert(err.response?.data?.message || 'Failed');
    }
  };

  const markNoShow = async (entryId) => {
    try {
      await client.post(`/api/staff/entries/${entryId}/no-show`);
      fetchQueue();
    } catch (err) {
      alert(err.response?.data?.message || 'Failed');
    }
  };

  const addCounter = async (e) => {
    e.preventDefault();
    try {
      await client.post(`/api/businesses/${activeBiz.id}/counters`, counterForm);
      setShowAddCounter(false);
      setCounterForm({ name: '', avgServiceTimeMinutes: 10, maxCapacity: 50 });
      fetchQueue();
    } catch (err) {
      alert(err.response?.data?.message || 'Failed');
    }
  };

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
          <h1 className="page-title">Queue Management</h1>
          <p className="page-subtitle">Real-time queue control for your business.</p>
        </motion.div>
        <div className="flex gap-2">
          <button onClick={() => setShowAddCounter(true)} className="btn-secondary !py-2">
            <Plus size={16} /> Add Counter
          </button>
          <button onClick={fetchQueue} className="btn-secondary !py-2 !px-3">
            <RefreshCw size={16} />
          </button>
        </div>
      </div>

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

      <div className="mt-8 space-y-6">
        {liveQueue.map((counterQueue, i) => (
          <motion.div key={counterQueue.counter.id} initial={{ opacity: 0, y: 15 }} animate={{ opacity: 1, y: 0 }}
            transition={{ delay: i * 0.1 }} className="card">
            <div className="flex items-center justify-between border-b border-gray-100 dark:border-gray-800/60 pb-4">
              <div>
                <h3 className="text-lg font-bold text-gray-900 dark:text-white">{counterQueue.counter.name}</h3>
                <div className="mt-1 flex items-center gap-4 text-sm text-gray-500 dark:text-gray-400">
                  <span className="flex items-center gap-1"><Users size={14} /> {counterQueue.counter.currentQueueLength} waiting</span>
                  <span className="flex items-center gap-1"><Clock size={14} /> ~{counterQueue.counter.avgServiceTimeMinutes} min/person</span>
                </div>
              </div>
              <button onClick={() => callNext(counterQueue.counter.id)} className="btn-primary !py-2.5">
                <PhoneCall size={16} /> Call Next
              </button>
            </div>

            {counterQueue.entries.length === 0 ? (
              <div className="py-8 text-center text-sm text-gray-400">Queue is empty</div>
            ) : (
              <div className="mt-4 space-y-2">
                {counterQueue.entries.map((entry, j) => (
                  <motion.div key={entry.entryId} initial={{ opacity: 0, x: -10 }} animate={{ opacity: 1, x: 0 }}
                    transition={{ delay: j * 0.05 }}
                    className="flex items-center justify-between rounded-xl bg-gray-50 dark:bg-surface-800 px-4 py-3">
                    <div className="flex items-center gap-4">
                      <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-gradient-to-br from-brand-600 to-brand-500 text-xs font-bold text-white shadow-sm">
                        {entry.tokenNumber}
                      </div>
                      <div>
                        <div className="text-sm font-semibold text-gray-900 dark:text-white">{entry.customerName}</div>
                        <div className="text-xs text-gray-400 dark:text-gray-500">Waiting {entry.waitingMinutes} min</div>
                      </div>
                    </div>
                    <div className="flex gap-2">
                      <button onClick={() => markServed(entry.entryId)}
                        className="rounded-lg bg-emerald-50 dark:bg-emerald-900/30 p-2 text-emerald-600 dark:text-emerald-400 hover:bg-emerald-100 dark:hover:bg-emerald-900/50 transition-colors"
                        title="Mark served">
                        <CheckCircle size={18} />
                      </button>
                      <button onClick={() => markNoShow(entry.entryId)}
                        className="rounded-lg bg-red-50 dark:bg-red-900/30 p-2 text-red-500 dark:text-red-400 hover:bg-red-100 dark:hover:bg-red-900/50 transition-colors"
                        title="No-show">
                        <XCircle size={18} />
                      </button>
                    </div>
                  </motion.div>
                ))}
              </div>
            )}
          </motion.div>
        ))}

        {liveQueue.length === 0 && (
          <div className="py-20 text-center text-gray-400">
            <p className="text-lg font-medium">No counters set up yet</p>
            <p className="text-sm">Add a counter to start managing queues.</p>
          </div>
        )}
      </div>

      {showAddCounter && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-sm p-4">
          <motion.div initial={{ scale: 0.95, opacity: 0 }} animate={{ scale: 1, opacity: 1 }}
            className="w-full max-w-md rounded-2xl bg-white dark:bg-surface-900 p-8 shadow-2xl">
            <h2 className="text-xl font-bold text-gray-900 dark:text-white">Add Counter</h2>
            <form onSubmit={addCounter} className="mt-6 space-y-4">
              <input required value={counterForm.name}
                onChange={e => setCounterForm(p => ({ ...p, name: e.target.value }))}
                placeholder="Counter name (e.g. Counter 1, General)" className="input-field" />
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="mb-1.5 block text-xs font-medium text-gray-600 dark:text-gray-400">Avg service time (min)</label>
                  <input type="number" min={1} max={120} value={counterForm.avgServiceTimeMinutes}
                    onChange={e => setCounterForm(p => ({ ...p, avgServiceTimeMinutes: parseInt(e.target.value) || 10 }))}
                    className="input-field" />
                </div>
                <div>
                  <label className="mb-1.5 block text-xs font-medium text-gray-600 dark:text-gray-400">Max capacity</label>
                  <input type="number" min={1} max={500} value={counterForm.maxCapacity}
                    onChange={e => setCounterForm(p => ({ ...p, maxCapacity: parseInt(e.target.value) || 50 }))}
                    className="input-field" />
                </div>
              </div>
              <div className="flex gap-3 pt-2">
                <button type="button" onClick={() => setShowAddCounter(false)} className="btn-secondary flex-1">Cancel</button>
                <button type="submit" className="btn-primary flex-1">Add Counter</button>
              </div>
            </form>
          </motion.div>
        </div>
      )}
    </div>
  );
}
