import { motion } from 'framer-motion';

const heroBlobs = [
  { gradient: 'from-violet-600/40 to-fuchsia-500/30', size: 600, x: '-10%', y: '-20%', dur: 20 },
  { gradient: 'from-cyan-400/25 to-sky-500/20', size: 450, x: '60%', y: '-15%', dur: 25 },
  { gradient: 'from-brand-500/35 to-purple-600/25', size: 500, x: '30%', y: '10%', dur: 22 },
  { gradient: 'from-fuchsia-400/20 to-pink-500/15', size: 380, x: '70%', y: '50%', dur: 18 },
  { gradient: 'from-indigo-500/25 to-brand-400/20', size: 420, x: '-5%', y: '60%', dur: 24 },
  { gradient: 'from-cyan-300/15 to-teal-400/10', size: 300, x: '50%', y: '70%', dur: 16 },
];

const subtleBlobs = [
  { gradient: 'from-brand-500/15 to-brand-300/10', size: 400, x: '-10%', y: '-15%', dur: 25 },
  { gradient: 'from-accent-400/10 to-cyan-300/5', size: 350, x: '70%', y: '10%', dur: 30 },
];

function Blob({ gradient, size, x, y, dur, index }) {
  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{
        opacity: 1,
        x: [0, 40, -30, 50, -20, 0],
        y: [0, -50, 30, -40, 60, 0],
        scale: [1, 1.15, 0.9, 1.1, 0.95, 1],
      }}
      transition={{
        opacity: { duration: 2, delay: index * 0.3 },
        x: { duration: dur, repeat: Infinity, ease: 'easeInOut' },
        y: { duration: dur * 1.1, repeat: Infinity, ease: 'easeInOut' },
        scale: { duration: dur * 0.9, repeat: Infinity, ease: 'easeInOut' },
      }}
      className={`absolute rounded-full bg-gradient-to-br ${gradient} blur-3xl`}
      style={{ width: size, height: size, left: x, top: y }}
    />
  );
}

function GridPattern() {
  return (
    <div className="absolute inset-0 opacity-[0.03] dark:opacity-[0.05]"
      style={{
        backgroundImage: `radial-gradient(circle, currentColor 1px, transparent 1px)`,
        backgroundSize: '32px 32px',
      }}
    />
  );
}

function FloatingOrbs() {
  const orbs = Array.from({ length: 20 }, (_, i) => ({
    x: `${Math.random() * 100}%`,
    y: `${Math.random() * 100}%`,
    size: 2 + Math.random() * 3,
    dur: 10 + Math.random() * 20,
    delay: Math.random() * 5,
  }));

  return (
    <>
      {orbs.map((orb, i) => (
        <motion.div
          key={i}
          className="absolute rounded-full bg-brand-400/30 dark:bg-brand-400/20"
          style={{ width: orb.size, height: orb.size, left: orb.x, top: orb.y }}
          animate={{
            y: [0, -30, 0],
            opacity: [0.2, 0.6, 0.2],
          }}
          transition={{
            duration: orb.dur,
            repeat: Infinity,
            delay: orb.delay,
            ease: 'easeInOut',
          }}
        />
      ))}
    </>
  );
}

export default function AnimatedBackground({ variant = 'hero', className = '' }) {
  const blobs = variant === 'subtle' ? subtleBlobs : heroBlobs;

  return (
    <div className={`pointer-events-none absolute inset-0 overflow-hidden ${className}`} aria-hidden="true">
      {blobs.map((blob, i) => (
        <Blob key={i} index={i} {...blob} />
      ))}
      {variant === 'hero' && (
        <>
          <GridPattern />
          <FloatingOrbs />
        </>
      )}
    </div>
  );
}
