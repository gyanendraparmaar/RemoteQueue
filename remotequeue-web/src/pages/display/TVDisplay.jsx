import { useState, useEffect, useCallback } from 'react';
import { useParams } from 'react-router-dom';
import { motion, AnimatePresence } from 'framer-motion';
import client from '../../api/client';

export default function TVDisplay() {
  const { businessId } = useParams();
  const [biz, setBiz] = useState(null);
  const [liveQueue, setLiveQueue] = useState([]);
  const [time, setTime] = useState(new Date());

  const fetchData = useCallback(async () => {
    try {
      const [bizResp, queueResp] = await Promise.all([
        client.get(`/api/businesses/${businessId}/public`),
        client.get(`/api/staff/businesses/${businessId}/queue`).catch(() => ({ data: { data: [] } })),
      ]);
      setBiz(bizResp.data.data);
      setLiveQueue(queueResp.data.data || []);
    } catch { /* retry next cycle */ }
  }, [businessId]);

  useEffect(() => {
    fetchData();
    const dataInterval = setInterval(fetchData, 5000);
    const clockInterval = setInterval(() => setTime(new Date()), 1000);
    return () => { clearInterval(dataInterval); clearInterval(clockInterval); };
  }, [fetchData]);

  const allEntries = liveQueue.flatMap(cq =>
    cq.entries.map(e => ({ ...e, counterName: cq.counter.name }))
  );
  const nowServing = allEntries.filter(e => e.status === 'CALLED' || e.status === 'SERVING');
  const nextUp = allEntries.filter(e => e.status === 'WAITING').slice(0, 8);
  const totalWaiting = allEntries.filter(e => e.status === 'WAITING').length;

  return (
    <div className="min-h-screen bg-surface-950 text-white p-8 flex flex-col">
      <div className="flex items-center justify-between mb-8">
        <div className="flex items-center gap-4">
          <div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-gradient-to-br from-brand-500 to-brand-700 text-2xl font-bold shadow-lg shadow-brand-500/20">Q</div>
          <div>
            <h1 className="font-display text-4xl font-extrabold">{biz?.name || 'Loading...'}</h1>
            <p className="text-lg text-gray-400 capitalize">{biz?.type?.toLowerCase()}</p>
          </div>
        </div>
        <div className="text-right">
          <div className="font-display text-5xl font-bold tabular-nums">
            {time.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
          </div>
          <div className="text-gray-500 text-sm">{time.toLocaleDateString([], { weekday: 'long', month: 'long', day: 'numeric' })}</div>
        </div>
      </div>

      <div className="flex-1 grid grid-cols-3 gap-8">
        <div className="col-span-2 rounded-3xl bg-gradient-to-br from-brand-600/10 to-brand-800/5 border-2 border-brand-500/20 p-8">
          <h2 className="text-xl font-bold text-brand-400 uppercase tracking-wider mb-6">Now Serving</h2>
          {nowServing.length === 0 ? (
            <div className="flex h-full items-center justify-center text-3xl text-gray-600">No one being served</div>
          ) : (
            <div className="grid grid-cols-2 gap-6">
              <AnimatePresence mode="popLayout">
                {nowServing.map(entry => (
                  <motion.div key={entry.entryId}
                    initial={{ scale: 0.8, opacity: 0 }} animate={{ scale: 1, opacity: 1 }} exit={{ scale: 0.8, opacity: 0 }}
                    className="rounded-2xl bg-gradient-to-br from-brand-500 to-brand-700 p-8 text-center shadow-xl shadow-brand-500/20">
                    <div className="text-6xl font-extrabold tracking-wider">{entry.tokenNumber}</div>
                    <div className="mt-3 text-xl text-brand-200">{entry.counterName}</div>
                  </motion.div>
                ))}
              </AnimatePresence>
            </div>
          )}
        </div>

        <div className="flex flex-col gap-6">
          <div className="rounded-3xl bg-surface-900 border border-gray-800/60 p-6 flex-1">
            <h2 className="text-lg font-bold text-gray-400 uppercase tracking-wider mb-4">Next Up</h2>
            <div className="space-y-3">
              <AnimatePresence>
                {nextUp.map((entry, i) => (
                  <motion.div key={entry.entryId}
                    initial={{ x: 20, opacity: 0 }} animate={{ x: 0, opacity: 1 }}
                    transition={{ delay: i * 0.05 }}
                    className="flex items-center justify-between rounded-xl bg-surface-800 px-5 py-3">
                    <div className="flex items-center gap-4">
                      <span className="text-sm font-medium text-gray-500">#{i + 1}</span>
                      <span className="text-lg font-bold">{entry.tokenNumber}</span>
                    </div>
                    <span className="text-sm text-gray-500">{entry.counterName}</span>
                  </motion.div>
                ))}
              </AnimatePresence>
              {nextUp.length === 0 && <p className="text-center text-gray-600 py-4">Queue is empty</p>}
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div className="rounded-2xl bg-surface-900 border border-gray-800/60 p-5 text-center">
              <div className="text-4xl font-extrabold gradient-text">{totalWaiting}</div>
              <div className="text-xs text-gray-500 mt-1">Waiting</div>
            </div>
            <div className="rounded-2xl bg-surface-900 border border-gray-800/60 p-5 text-center">
              <div className="text-4xl font-extrabold text-emerald-400">{liveQueue.length}</div>
              <div className="text-xs text-gray-500 mt-1">Counters</div>
            </div>
          </div>
        </div>
      </div>

      <div className="mt-8 rounded-2xl bg-surface-900/50 border border-gray-800/60 px-6 py-4 text-center text-sm text-gray-500">
        Powered by <span className="font-bold gradient-text">RemoteQueue</span> — Join the queue from your phone at <span className="text-white font-semibold">remotequeue.app</span>
      </div>
    </div>
  );
}
