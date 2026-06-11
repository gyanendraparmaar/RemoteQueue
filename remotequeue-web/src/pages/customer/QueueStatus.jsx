import { useState, useEffect, useRef } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { motion, AnimatePresence } from 'framer-motion';
import { Clock, Users, X, PartyPopper, Share2, Volume2, VolumeX, Check } from 'lucide-react';
import client from '../../api/client';
import AnimatedBackground from '../../components/AnimatedBackground';

export default function QueueStatus() {
  const { entryId } = useParams();
  const navigate = useNavigate();
  const [data, setData] = useState(null);
  const [called, setCalled] = useState(false);
  const [completed, setCompleted] = useState(false);
  const [voiceEnabled, setVoiceEnabled] = useState(true);
  const [shared, setShared] = useState(false);
  const eventSourceRef = useRef(null);

  useEffect(() => {
    fetchPosition();
    connectSSE();
    return () => { eventSourceRef.current?.close(); };
  }, [entryId]);

  const fetchPosition = async () => {
    try {
      const { data: resp } = await client.get(`/api/queue/position/${entryId}`);
      setData(resp.data);
      if (resp.data.status === 'CALLED') setCalled(true);
      if (resp.data.status === 'SERVED' || resp.data.status === 'CANCELLED') setCompleted(true);
    } catch { /* handle */ }
  };

  const connectSSE = () => {
    const baseUrl = import.meta.env.VITE_API_URL || 'http://localhost:8080';
    const es = new EventSource(`${baseUrl}/api/queue/stream/${entryId}`);
    eventSourceRef.current = es;

    es.addEventListener('position', (e) => {
      try {
        const update = JSON.parse(e.data);
        setData(prev => ({ ...prev, ...update }));
      } catch { /* ignore */ }
    });

    es.addEventListener('called', () => {
      setCalled(true);
      setData(prev => prev ? { ...prev, status: 'CALLED', position: 0 } : prev);
    });

    es.addEventListener('completed', () => {
      setCompleted(true);
      es.close();
    });

    es.onerror = () => { setTimeout(connectSSE, 3000); es.close(); };
  };

  useEffect(() => {
    if (called && voiceEnabled && data) {
      speak(`Token ${data.tokenNumber}, please proceed to ${data.counterName}`);
    }
  }, [called]);

  const speak = (text) => {
    if (!('speechSynthesis' in window)) return;
    window.speechSynthesis.cancel();
    const utterance = new SpeechSynthesisUtterance(text);
    utterance.rate = 0.9;
    utterance.pitch = 1;
    utterance.volume = 1;
    window.speechSynthesis.speak(utterance);
  };

  const sharePosition = async () => {
    if (!data) return;
    const text = `I'm #${data.position} in queue at ${data.businessName}! Token: ${data.tokenNumber}. ~${data.estimatedWaitMinutes} min wait. Skip the line with RemoteQueue!`;
    const url = window.location.href;

    try {
      if (navigator.share) {
        await navigator.share({ title: 'RemoteQueue — My Queue Position', text, url });
      } else {
        await navigator.clipboard.writeText(`${text}\n${url}`);
        setShared(true);
        setTimeout(() => setShared(false), 2000);
      }
    } catch { /* user cancelled */ }
  };

  const leaveQueue = async () => {
    if (!confirm('Leave the queue?')) return;
    try {
      await client.delete(`/api/queue/${entryId}`);
      navigate('/browse');
    } catch (err) {
      alert(err.response?.data?.message || 'Failed');
    }
  };

  if (!data) {
    return (
      <div className="flex h-[70vh] items-center justify-center">
        <div className="h-12 w-12 animate-spin rounded-full border-4 border-brand-200 border-t-brand-600" />
      </div>
    );
  }

  const progress = data.totalInQueue > 0
    ? Math.max(0, 1 - (data.position - 1) / data.totalInQueue)
    : 1;
  const circumference = 2 * Math.PI * 80;

  return (
    <div className="relative flex min-h-[calc(100vh-4rem)] items-center justify-center px-4 py-8 overflow-hidden">
      <AnimatedBackground variant="subtle" />
      <motion.div initial={{ opacity: 0, scale: 0.95 }} animate={{ opacity: 1, scale: 1 }}
        className="relative w-full max-w-md text-center">

        <AnimatePresence mode="wait">
          {completed ? (
            <motion.div key="done" initial={{ opacity: 0, scale: 0.8 }} animate={{ opacity: 1, scale: 1 }}
              className="card !p-10 shadow-card-hover">
              <motion.div initial={{ rotate: -20, scale: 0 }} animate={{ rotate: 0, scale: 1 }}
                transition={{ type: 'spring', stiffness: 200 }}>
                <PartyPopper size={64} className="mx-auto text-brand-500" />
              </motion.div>
              <h2 className="mt-6 font-display text-2xl font-bold text-gray-900 dark:text-white">All Done!</h2>
              <p className="mt-2 text-gray-500 dark:text-gray-400">Thanks for using RemoteQueue. Hope you had a great experience!</p>
              <button onClick={() => navigate('/browse')} className="btn-primary mt-8">Browse More</button>
            </motion.div>

          ) : called ? (
            <motion.div key="called" initial={{ opacity: 0, scale: 0.8 }} animate={{ opacity: 1, scale: 1 }}
              className="card !p-10 !border-brand-300/50 !bg-gradient-to-br !from-brand-50 !to-white dark:!from-brand-950 dark:!to-surface-900 dark:!border-brand-800/50 shadow-glow-lg">
              <motion.div animate={{ scale: [1, 1.1, 1] }} transition={{ repeat: Infinity, duration: 1.5 }}>
                <div className="mx-auto flex h-24 w-24 items-center justify-center rounded-full bg-gradient-to-br from-brand-500 to-brand-700 text-white shadow-xl shadow-brand-500/30">
                  <span className="font-display text-3xl font-extrabold">!</span>
                </div>
              </motion.div>
              <h2 className="mt-6 font-display text-2xl font-bold text-brand-900 dark:text-brand-100">It's Your Turn!</h2>
              <p className="mt-2 text-brand-700 dark:text-brand-300">
                Head to <span className="font-bold">{data.counterName}</span> now
              </p>
              <div className="mt-4 inline-flex items-center gap-2 rounded-full bg-brand-100 dark:bg-brand-900/50 px-4 py-2 text-sm font-bold text-brand-800 dark:text-brand-200">
                Token: {data.tokenNumber}
              </div>
              <button onClick={() => setVoiceEnabled(!voiceEnabled)}
                className="mt-4 flex items-center gap-1.5 mx-auto text-xs text-brand-600 dark:text-brand-400 hover:underline">
                {voiceEnabled ? <Volume2 size={14} /> : <VolumeX size={14} />}
                {voiceEnabled ? 'Voice On' : 'Voice Off'}
              </button>
            </motion.div>

          ) : (
            <motion.div key="waiting" className="card !p-8 shadow-card-hover">
              <div className="mb-2 text-sm font-medium text-gray-500 dark:text-gray-400">{data.businessName}</div>
              <div className="text-xs text-gray-400 dark:text-gray-500">{data.counterName}</div>

              <motion.div initial={{ scale: 0.5 }} animate={{ scale: 1 }}
                className="mx-auto mt-6 inline-flex items-center rounded-2xl bg-gradient-to-r from-brand-600 to-brand-500 px-6 py-3 text-xl font-extrabold tracking-wider text-white shadow-xl shadow-brand-500/25">
                {data.tokenNumber}
              </motion.div>

              <div className="relative mx-auto mt-8 h-48 w-48">
                <svg className="h-full w-full -rotate-90" viewBox="0 0 180 180">
                  <circle cx="90" cy="90" r="80" fill="none" stroke="currentColor" strokeWidth="8" className="text-gray-100 dark:text-gray-800" />
                  <defs>
                    <linearGradient id="progressGrad" x1="0%" y1="0%" x2="100%" y2="0%">
                      <stop offset="0%" stopColor="#9333ea" />
                      <stop offset="100%" stopColor="#06b6d4" />
                    </linearGradient>
                  </defs>
                  <motion.circle cx="90" cy="90" r="80" fill="none" stroke="url(#progressGrad)" strokeWidth="8"
                    strokeLinecap="round" strokeDasharray={circumference}
                    initial={{ strokeDashoffset: circumference }}
                    animate={{ strokeDashoffset: circumference * (1 - progress) }}
                    transition={{ duration: 1, ease: 'easeOut' }} />
                </svg>
                <div className="absolute inset-0 flex flex-col items-center justify-center">
                  <span className="text-xs font-medium text-gray-400 uppercase tracking-wider">Position</span>
                  <motion.span key={data.position}
                    initial={{ scale: 1.3, opacity: 0 }} animate={{ scale: 1, opacity: 1 }}
                    className="font-display text-5xl font-extrabold text-gray-900 dark:text-white">
                    {data.position}
                  </motion.span>
                  <span className="text-sm text-gray-400">of {data.totalInQueue}</span>
                </div>
              </div>

              <div className="mt-6 flex items-center justify-center gap-6">
                <div className="flex items-center gap-2 text-sm text-gray-500 dark:text-gray-400">
                  <Clock size={16} className="text-brand-500" />
                  <span>~<span className="font-bold text-gray-900 dark:text-white">{data.estimatedWaitMinutes}</span> min</span>
                </div>
                <div className="flex items-center gap-2 text-sm text-gray-500 dark:text-gray-400">
                  <Users size={16} className="text-brand-500" />
                  <span><span className="font-bold text-gray-900 dark:text-white">{data.totalInQueue}</span> in queue</span>
                </div>
              </div>

              <div className="mt-8 flex items-center justify-center gap-1.5">
                {Array.from({ length: Math.min(data.totalInQueue, 12) }).map((_, i) => (
                  <motion.div key={i}
                    initial={{ scale: 0 }} animate={{ scale: 1 }} transition={{ delay: i * 0.05 }}
                    className={`h-3 w-3 rounded-full transition-colors ${
                      i < (data.position - 1) ? 'bg-brand-500' : i === (data.position - 1) ? 'bg-brand-600 ring-4 ring-brand-200 dark:ring-brand-800' : 'bg-gray-200 dark:bg-gray-700'
                    }`} />
                ))}
              </div>

              <div className="mt-8 flex items-center justify-center gap-3">
                <button onClick={sharePosition}
                  className="btn-secondary !px-4 !py-2.5 !text-sm">
                  {shared ? <><Check size={16} className="text-emerald-500" /> Copied!</> : <><Share2 size={16} /> Share</>}
                </button>
                <button onClick={() => setVoiceEnabled(!voiceEnabled)}
                  className="btn-secondary !px-4 !py-2.5 !text-sm">
                  {voiceEnabled ? <Volume2 size={16} /> : <VolumeX size={16} />}
                  Voice {voiceEnabled ? 'On' : 'Off'}
                </button>
              </div>

              <button onClick={leaveQueue}
                className="mt-4 inline-flex items-center gap-1.5 text-sm font-medium text-red-500 hover:text-red-600 transition-colors">
                <X size={16} /> Leave Queue
              </button>
            </motion.div>
          )}
        </AnimatePresence>
      </motion.div>
    </div>
  );
}
