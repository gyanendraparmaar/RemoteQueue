import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { MapPin, Star, Clock, Users, ArrowRight, QrCode, X } from 'lucide-react';
import { QRCodeSVG } from 'qrcode.react';
import client from '../../api/client';
import { useAuth } from '../../context/AuthContext';

export default function BusinessDetail() {
  const { id } = useParams();
  const { user } = useAuth();
  const navigate = useNavigate();
  const [biz, setBiz] = useState(null);
  const [loading, setLoading] = useState(true);
  const [joining, setJoining] = useState(null);
  const [showQR, setShowQR] = useState(false);

  useEffect(() => {
    client.get(`/api/businesses/${id}/public`)
      .then(({ data }) => setBiz(data.data))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, [id]);

  const joinQueue = async (counterId) => {
    if (!user) { navigate('/login'); return; }
    setJoining(counterId);
    try {
      const { data } = await client.post(`/api/queue/join/${id}`, { counterId });
      navigate(`/queue/${data.data.entryId}`);
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to join queue');
    }
    setJoining(null);
  };

  const qrUrl = typeof window !== 'undefined' ? window.location.href : '';

  if (loading) {
    return (
      <div className="flex h-[60vh] items-center justify-center">
        <div className="h-10 w-10 animate-spin rounded-full border-4 border-brand-200 border-t-brand-600" />
      </div>
    );
  }

  if (!biz) return <div className="py-20 text-center text-gray-400 dark:text-gray-600">Business not found</div>;

  return (
    <div className="mx-auto max-w-4xl px-4 py-8 sm:px-6">
      <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }}>
        {biz.imageUrl && (
          <div className="mb-6 h-56 overflow-hidden rounded-2xl bg-gray-100 dark:bg-surface-800 sm:h-72">
            <img src={biz.imageUrl} alt={biz.name} className="h-full w-full object-cover" />
          </div>
        )}

        <div className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
          <div>
            <div className="flex items-center gap-3">
              <h1 className="font-display text-3xl font-bold text-gray-900 dark:text-white tracking-tight">{biz.name}</h1>
              {biz.averageRating > 0 && (
                <div className="flex items-center gap-1 rounded-lg bg-amber-50 dark:bg-amber-900/30 px-2.5 py-1 text-sm font-bold text-amber-700 dark:text-amber-400">
                  <Star size={14} fill="currentColor" /> {biz.averageRating?.toFixed(1)}
                  <span className="text-xs font-normal text-amber-600 dark:text-amber-500">({biz.totalReviews})</span>
                </div>
              )}
            </div>
            <div className="mt-2 flex flex-wrap items-center gap-3 text-sm text-gray-500 dark:text-gray-400">
              <span className="inline-flex items-center gap-1 rounded-full bg-gray-100 dark:bg-surface-800 px-3 py-1 text-xs font-semibold text-gray-600 dark:text-gray-300 capitalize">
                {biz.type?.toLowerCase()}
              </span>
              {biz.city && <span className="flex items-center gap-1"><MapPin size={14} /> {biz.address || biz.city}</span>}
              {biz.phone && <span>{biz.phone}</span>}
            </div>
            {biz.description && <p className="mt-4 text-sm leading-relaxed text-gray-500 dark:text-gray-400">{biz.description}</p>}
          </div>
          <button onClick={() => setShowQR(true)}
            className="btn-secondary !py-2.5 shrink-0">
            <QrCode size={16} /> QR Code
          </button>
        </div>

        <div className="mt-10">
          <h2 className="text-xl font-bold text-gray-900 dark:text-white">Available Counters</h2>
          <p className="mt-1 text-sm text-gray-500 dark:text-gray-400">Pick a counter and join the queue.</p>

          <div className="mt-6 grid gap-4 sm:grid-cols-2">
            {(biz.counters || []).filter(c => c.active).map(counter => (
              <div key={counter.id}
                className="card flex items-center justify-between !py-5 transition-all hover:shadow-card-hover hover:border-brand-200/60 dark:hover:border-brand-800/50">
                <div>
                  <h3 className="text-lg font-bold text-gray-900 dark:text-white">{counter.name}</h3>
                  <div className="mt-1.5 flex items-center gap-3 text-sm text-gray-500 dark:text-gray-400">
                    <span className="badge-live">
                      <Users size={12} /> {counter.currentQueueLength || 0} waiting
                    </span>
                    <span className="flex items-center gap-1">
                      <Clock size={12} /> ~{(counter.currentQueueLength || 0) * counter.avgServiceTimeMinutes} min
                    </span>
                  </div>
                </div>
                <button onClick={() => joinQueue(counter.id)} disabled={joining === counter.id}
                  className="btn-primary !rounded-xl !px-5 !py-2.5 !text-sm">
                  {joining === counter.id ? '...' : <>Join <ArrowRight size={16} /></>}
                </button>
              </div>
            ))}
            {(!biz.counters || biz.counters.filter(c => c.active).length === 0) && (
              <p className="col-span-2 py-8 text-center text-gray-400">No active counters at the moment.</p>
            )}
          </div>
        </div>
      </motion.div>

      {showQR && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm p-4" onClick={() => setShowQR(false)}>
          <motion.div initial={{ scale: 0.9, opacity: 0 }} animate={{ scale: 1, opacity: 1 }}
            onClick={e => e.stopPropagation()}
            className="w-full max-w-sm rounded-2xl bg-white dark:bg-surface-900 p-8 shadow-2xl text-center">
            <div className="flex items-center justify-between mb-6">
              <h3 className="text-lg font-bold text-gray-900 dark:text-white">Scan to Join Queue</h3>
              <button onClick={() => setShowQR(false)} className="text-gray-400 hover:text-gray-600 transition-colors"><X size={20} /></button>
            </div>
            <div className="mx-auto inline-block rounded-2xl bg-white p-4 shadow-sm">
              <QRCodeSVG value={qrUrl} size={200} level="H" />
            </div>
            <p className="mt-4 text-sm text-gray-500 dark:text-gray-400">
              Print this QR code and display it at your entrance. Customers scan it to instantly join the queue.
            </p>
            <p className="mt-2 text-xs text-gray-400 break-all">{qrUrl}</p>
          </motion.div>
        </div>
      )}
    </div>
  );
}
