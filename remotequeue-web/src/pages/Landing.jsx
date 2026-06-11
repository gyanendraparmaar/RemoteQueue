import { Link } from 'react-router-dom';
import { motion } from 'framer-motion';
import { Clock, Zap, BarChart3, Building2, Stethoscope, Scissors, Landmark, Pill, ArrowRight, Shield, Smartphone, Globe, QrCode, MonitorPlay } from 'lucide-react';
import AnimatedBackground from '../components/AnimatedBackground';

const fadeUp = { hidden: { opacity: 0, y: 30 }, visible: { opacity: 1, y: 0 } };

const types = [
  { icon: Building2, label: 'Restaurants', color: 'bg-orange-100 text-orange-600 dark:bg-orange-900/30 dark:text-orange-400' },
  { icon: Stethoscope, label: 'Clinics', color: 'bg-blue-100 text-blue-600 dark:bg-blue-900/30 dark:text-blue-400' },
  { icon: Scissors, label: 'Salons', color: 'bg-pink-100 text-pink-600 dark:bg-pink-900/30 dark:text-pink-400' },
  { icon: Landmark, label: 'Banks', color: 'bg-emerald-100 text-emerald-600 dark:bg-emerald-900/30 dark:text-emerald-400' },
  { icon: Pill, label: 'Pharmacies', color: 'bg-violet-100 text-violet-600 dark:bg-violet-900/30 dark:text-violet-400' },
  { icon: Building2, label: 'Government', color: 'bg-slate-100 text-slate-600 dark:bg-slate-800/50 dark:text-slate-400' },
];

const steps = [
  { num: '01', title: 'Find a Place', desc: 'Browse nearby businesses and see live queue lengths in real time.', accent: 'from-brand-500 to-brand-400' },
  { num: '02', title: 'Join Remotely', desc: 'Tap to join. Get a virtual token and track your position live.', accent: 'from-brand-400 to-accent-400' },
  { num: '03', title: 'Show Up on Time', desc: "Get notified when it's your turn. Walk in and get served instantly.", accent: 'from-accent-400 to-accent-500' },
];

const features = [
  { icon: Zap, title: 'Real-time SSE', desc: 'Live position push to every client', color: 'text-amber-400' },
  { icon: Clock, title: 'Smart ETA', desc: 'Rolling average wait prediction', color: 'text-cyan-400' },
  { icon: BarChart3, title: 'Analytics', desc: 'Peak hours, heatmaps & trends', color: 'text-brand-400' },
  { icon: Shield, title: 'JWT Auth', desc: 'Secure multi-role access control', color: 'text-emerald-400' },
  { icon: Smartphone, title: 'Telegram Bot', desc: 'Join & track via messaging', color: 'text-blue-400' },
  { icon: Globe, title: 'Multi-tenant', desc: 'Businesses, staff & customers', color: 'text-rose-400' },
  { icon: QrCode, title: 'QR Codes', desc: 'Scan to join from entrance', color: 'text-orange-400' },
  { icon: MonitorPlay, title: 'TV Display', desc: 'Kiosk mode for waiting areas', color: 'text-purple-400' },
];

export default function Landing() {
  return (
    <div className="overflow-hidden">
      {/* Hero */}
      <section className="relative min-h-[90vh] flex items-center">
        <AnimatedBackground variant="hero" />

        <div className="relative mx-auto max-w-7xl px-4 pb-24 pt-20 sm:px-6 lg:pt-28 w-full">
          <motion.div initial="hidden" animate="visible" variants={fadeUp} transition={{ duration: 0.6 }}
            className="mx-auto max-w-3xl text-center">
            <motion.div initial={{ opacity: 0, scale: 0.9 }} animate={{ opacity: 1, scale: 1 }} transition={{ delay: 0.1 }}
              className="mb-6 inline-flex items-center gap-2 rounded-full border border-brand-200/60 bg-white/60 px-4 py-1.5 text-xs font-semibold text-brand-700 backdrop-blur-md dark:border-brand-800/50 dark:bg-brand-950/40 dark:text-brand-300 shadow-sm">
              <span className="relative flex h-2 w-2"><span className="absolute inline-flex h-full w-full animate-ping rounded-full bg-emerald-500 opacity-75" /><span className="relative inline-flex h-2 w-2 rounded-full bg-emerald-500" /></span>
              Live queues · Real-time tracking · Zero waiting
            </motion.div>

            <h1 className="font-display text-5xl font-extrabold tracking-tight text-gray-900 dark:text-white sm:text-7xl lg:text-8xl">
              Never Wait in<br />
              <span className="gradient-text">Line Again</span>
            </h1>

            <p className="mx-auto mt-6 max-w-xl text-lg leading-relaxed text-gray-500 dark:text-gray-400 sm:text-xl">
              Join real-world queues remotely from your phone. Track your position live.
              Show up only when it's your turn.
            </p>

            <div className="mt-10 flex flex-col items-center gap-4 sm:flex-row sm:justify-center">
              <Link to="/register" className="btn-primary !px-8 !py-4 !text-base !shadow-xl !shadow-brand-500/20 group">
                Get Started Free <ArrowRight size={18} className="group-hover:translate-x-1 transition-transform" />
              </Link>
              <Link to="/browse" className="btn-secondary !px-8 !py-4 !text-base backdrop-blur-sm">
                Browse Queues
              </Link>
            </div>
          </motion.div>

          {/* Stats card */}
          <motion.div initial={{ opacity: 0, y: 50 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.4, duration: 0.7 }}
            className="mx-auto mt-20 max-w-4xl">
            <div className="rounded-2xl border border-white/40 bg-white/60 p-8 shadow-card backdrop-blur-xl dark:border-gray-800/40 dark:bg-surface-900/60">
              <div className="grid grid-cols-3 gap-6 text-center">
                {[
                  { val: '2.4K+', label: 'People skip lines daily' },
                  { val: '340+', label: 'Businesses onboarded' },
                  { val: '12 min', label: 'Average time saved' },
                ].map((stat, i) => (
                  <motion.div key={i} initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.6 + i * 0.1 }}>
                    <div className="text-4xl font-extrabold gradient-text">{stat.val}</div>
                    <div className="mt-1 text-sm text-gray-500 dark:text-gray-400">{stat.label}</div>
                  </motion.div>
                ))}
              </div>
            </div>
          </motion.div>
        </div>
      </section>

      {/* How it works */}
      <section className="relative bg-white py-24 dark:bg-surface-900/50 overflow-hidden">
        <AnimatedBackground variant="subtle" />
        <div className="relative mx-auto max-w-7xl px-4 sm:px-6">
          <motion.div initial="hidden" whileInView="visible" viewport={{ once: true }} variants={fadeUp}
            className="text-center">
            <div className="badge-brand mx-auto mb-4 w-fit">How It Works</div>
            <h2 className="font-display text-3xl font-bold text-gray-900 dark:text-white sm:text-4xl tracking-tight">Three Steps. Zero Waiting.</h2>
            <p className="mt-3 text-gray-500 dark:text-gray-400">Simple enough for anyone.</p>
          </motion.div>

          <div className="mt-16 grid gap-6 md:grid-cols-3">
            {steps.map((step, i) => (
              <motion.div key={i} initial="hidden" whileInView="visible" viewport={{ once: true }}
                variants={fadeUp} transition={{ delay: i * 0.15 }}
                className="group relative rounded-2xl border border-gray-100 bg-white/80 p-8 backdrop-blur-sm transition-all duration-300 hover:shadow-glow hover:border-brand-200/60 dark:border-gray-800/50 dark:bg-surface-800/50 dark:hover:border-brand-800/50">
                <div className={`inline-flex h-12 w-12 items-center justify-center rounded-2xl bg-gradient-to-br ${step.accent} text-white text-sm font-bold shadow-lg shadow-brand-500/20 group-hover:shadow-xl group-hover:scale-110 transition-all duration-300`}>{step.num}</div>
                <h3 className="mt-5 text-xl font-bold text-gray-900 dark:text-white">{step.title}</h3>
                <p className="mt-2 text-sm leading-relaxed text-gray-500 dark:text-gray-400">{step.desc}</p>
              </motion.div>
            ))}
          </div>
        </div>
      </section>

      {/* Business types */}
      <section className="relative py-24 dark:bg-surface-950 overflow-hidden">
        <div className="relative mx-auto max-w-7xl px-4 sm:px-6">
          <motion.div initial="hidden" whileInView="visible" viewport={{ once: true }} variants={fadeUp}
            className="text-center">
            <h2 className="font-display text-3xl font-bold text-gray-900 dark:text-white sm:text-4xl tracking-tight">Works Everywhere</h2>
            <p className="mt-3 text-gray-500 dark:text-gray-400">Any business with a queue can use RemoteQueue.</p>
          </motion.div>

          <div className="mt-14 grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-6">
            {types.map((t, i) => (
              <motion.div key={i} initial="hidden" whileInView="visible" viewport={{ once: true }}
                variants={fadeUp} transition={{ delay: i * 0.07 }}
                className="card flex flex-col items-center gap-3 !p-6 text-center hover:shadow-card-hover hover:-translate-y-1 transition-all duration-300 cursor-default group">
                <div className={`flex h-12 w-12 items-center justify-center rounded-xl ${t.color} group-hover:scale-110 transition-transform duration-300`}>
                  <t.icon size={22} />
                </div>
                <span className="text-sm font-semibold text-gray-700 dark:text-gray-300">{t.label}</span>
              </motion.div>
            ))}
          </div>
        </div>
      </section>

      {/* Features */}
      <section className="relative bg-surface-950 py-24 text-white overflow-hidden">
        <div className="pointer-events-none absolute inset-0">
          <div className="absolute -left-40 top-20 h-[500px] w-[500px] rounded-full bg-brand-600/10 blur-3xl" />
          <div className="absolute -right-20 bottom-20 h-[400px] w-[400px] rounded-full bg-accent-500/10 blur-3xl" />
        </div>

        <div className="relative mx-auto max-w-7xl px-4 sm:px-6">
          <motion.div initial="hidden" whileInView="visible" viewport={{ once: true }} variants={fadeUp}
            className="mx-auto max-w-2xl text-center mb-16">
            <div className="badge-brand !bg-brand-900/50 !text-brand-300 mx-auto mb-4 w-fit">Tech Stack</div>
            <h2 className="font-display text-3xl font-bold sm:text-4xl tracking-tight">Built for Speed.<br /><span className="gradient-text">Powered by Redis.</span></h2>
            <p className="mt-4 text-gray-400 leading-relaxed">
              Real-time position tracking. Atomic token generation. Sub-millisecond queue operations.
              Every queue mutation broadcasts instantly to all connected clients via SSE.
            </p>
          </motion.div>

          <div className="grid grid-cols-2 gap-4 md:grid-cols-4">
            {features.map((f, i) => (
              <motion.div key={i} initial="hidden" whileInView="visible" viewport={{ once: true }}
                variants={fadeUp} transition={{ delay: i * 0.06 }}
                className="group rounded-2xl border border-gray-800/60 bg-gray-900/40 p-5 backdrop-blur-sm hover:border-gray-700/80 hover:bg-gray-800/40 transition-all duration-300">
                <div className={`inline-flex h-10 w-10 items-center justify-center rounded-xl bg-white/5 ${f.color} group-hover:scale-110 transition-transform duration-300`}>
                  <f.icon size={20} />
                </div>
                <h4 className="mt-3 text-sm font-semibold">{f.title}</h4>
                <p className="mt-1 text-xs text-gray-500">{f.desc}</p>
              </motion.div>
            ))}
          </div>
        </div>
      </section>

      {/* CTA */}
      <section className="relative py-24 overflow-hidden dark:bg-surface-950">
        <AnimatedBackground variant="subtle" />
        <div className="relative mx-auto max-w-3xl px-4 text-center sm:px-6">
          <motion.div initial="hidden" whileInView="visible" viewport={{ once: true }} variants={fadeUp}>
            <h2 className="font-display text-3xl font-bold text-gray-900 dark:text-white sm:text-5xl tracking-tight">Ready to stop waiting?</h2>
            <p className="mt-4 text-lg text-gray-500 dark:text-gray-400">Join RemoteQueue today and reclaim your time.</p>
            <div className="mt-8">
              <Link to="/register" className="btn-primary !px-10 !py-4 !text-base !shadow-xl !shadow-brand-500/20">Create Free Account</Link>
            </div>
          </motion.div>
        </div>
      </section>

      {/* Footer */}
      <footer className="border-t border-gray-200/60 bg-white py-8 dark:border-gray-800/50 dark:bg-surface-950">
        <div className="mx-auto max-w-7xl px-4 sm:px-6">
          <div className="flex flex-col items-center gap-4 sm:flex-row sm:justify-between">
            <div className="flex items-center gap-2">
              <div className="flex h-7 w-7 items-center justify-center rounded-lg bg-gradient-to-br from-brand-500 to-brand-700 text-white font-bold text-xs shadow-sm">Q</div>
              <span className="font-display text-sm font-bold text-gray-900 dark:text-white">Remote<span className="text-brand-500">Queue</span></span>
            </div>
            <p className="text-sm text-gray-400">Built with Spring Boot, PostgreSQL, Redis & React.</p>
          </div>
        </div>
      </footer>
    </div>
  );
}
