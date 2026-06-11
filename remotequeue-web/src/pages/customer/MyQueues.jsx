import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { motion } from 'framer-motion';
import { Clock, ArrowRight } from 'lucide-react';
import client from '../../api/client';

export default function MyQueues() {
  const [queues, setQueues] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    client.get('/api/queue/my-active')
      .then(({ data }) => setQueues(data.data || []))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return (
      <div className="flex h-[60vh] items-center justify-center">
        <div className="h-10 w-10 animate-spin rounded-full border-4 border-brand-200 border-t-brand-600" />
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-3xl px-4 py-8 sm:px-6">
      <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }}>
        <h1 className="page-title">My Active Queues</h1>
        <p className="page-subtitle">Track all your active queue entries.</p>
      </motion.div>

      {queues.length === 0 ? (
        <div className="mt-20 text-center text-gray-400">
          <p className="text-lg font-medium">You're not in any queue</p>
          <Link to="/browse" className="btn-primary mt-4">Browse Businesses</Link>
        </div>
      ) : (
        <div className="mt-8 space-y-4">
          {queues.map((q, i) => (
            <motion.div key={q.entryId} initial={{ opacity: 0, y: 15 }} animate={{ opacity: 1, y: 0 }}
              transition={{ delay: i * 0.1 }}>
              <Link to={`/queue/${q.entryId}`}
                className="card group flex items-center justify-between transition-all hover:shadow-card-hover hover:border-brand-200/60 dark:hover:border-brand-800/50">
                <div>
                  <h3 className="text-lg font-bold text-gray-900 dark:text-white group-hover:text-brand-600 dark:group-hover:text-brand-400 transition-colors">
                    {q.businessName}
                  </h3>
                  <div className="mt-1 text-sm text-gray-500 dark:text-gray-400">{q.counterName}</div>
                  <div className="mt-2 flex items-center gap-4">
                    <span className="inline-flex items-center rounded-xl bg-gradient-to-r from-brand-600 to-brand-500 px-3 py-1 text-xs font-bold text-white shadow-sm">
                      {q.tokenNumber}
                    </span>
                    <span className={`text-sm font-semibold ${
                      q.status === 'CALLED' ? 'text-brand-600 dark:text-brand-400' : 'text-gray-600 dark:text-gray-400'
                    }`}>
                      {q.status === 'CALLED' ? "It's your turn!" : `Position #${q.position}`}
                    </span>
                  </div>
                </div>
                <div className="flex flex-col items-end gap-2">
                  <div className="flex items-center gap-1 text-sm text-gray-500 dark:text-gray-400">
                    <Clock size={14} /> ~{q.estimatedWaitMinutes} min
                  </div>
                  <ArrowRight size={18} className="text-gray-300 group-hover:text-brand-500 transition-colors" />
                </div>
              </Link>
            </motion.div>
          ))}
        </div>
      )}
    </div>
  );
}
