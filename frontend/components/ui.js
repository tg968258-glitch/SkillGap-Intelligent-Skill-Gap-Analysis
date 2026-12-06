'use client';
import { LEVELS } from '@/lib/api';

export function Spinner({ label = 'Loading…' }) {
  return (
    <div className="flex items-center justify-center gap-3 py-16 text-slate-500">
      <span className="h-5 w-5 animate-spin rounded-full border-2 border-brand-500 border-t-transparent" />
      <span className="text-sm">{label}</span>
    </div>
  );
}

export function ErrorBox({ message }) {
  if (!message) return null;
  return <div role="alert" className="rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">{message}</div>;
}

export function PageHeader({ title, subtitle, children }) {
  return (
    <div className="mb-6 flex flex-wrap items-end justify-between gap-3">
      <div>
        <h1 className="text-2xl font-bold tracking-tight text-slate-900">{title}</h1>
        {subtitle && <p className="mt-1 text-sm text-slate-500">{subtitle}</p>}
      </div>
      <div className="flex flex-wrap gap-2">{children}</div>
    </div>
  );
}

export function EmptyState({ title, text, children }) {
  return (
    <div className="card flex flex-col items-center py-12 text-center">
      <div className="mb-3 flex h-12 w-12 items-center justify-center rounded-full bg-brand-50 text-xl">🎯</div>
      <h3 className="font-semibold text-slate-900">{title}</h3>
      <p className="mt-1 max-w-md text-sm text-slate-500">{text}</p>
      <div className="mt-4">{children}</div>
    </div>
  );
}

export function Ring({ percent, size = 150, stroke = 12, label }) {
  const r = (size - stroke) / 2;
  const c = 2 * Math.PI * r;
  const p = Math.max(0, Math.min(100, percent));
  const color = p >= 75 ? '#10b981' : p >= 40 ? '#6366f1' : '#f59e0b';
  return (
    <div className="relative inline-flex items-center justify-center" style={{ width: size, height: size }}>
      <svg width={size} height={size} className="-rotate-90">
        <circle cx={size / 2} cy={size / 2} r={r} fill="none" stroke="#e2e8f0" strokeWidth={stroke} />
        <circle cx={size / 2} cy={size / 2} r={r} fill="none" stroke={color} strokeWidth={stroke} strokeLinecap="round"
          strokeDasharray={c} strokeDashoffset={c - (p / 100) * c} style={{ transition: 'stroke-dashoffset .6s ease' }} />
      </svg>
      <div className="absolute text-center">
        <div className="text-3xl font-bold text-slate-900">{p.toFixed(1).replace(/\.0$/, '')}%</div>
        {label && <div className="text-xs text-slate-500">{label}</div>}
      </div>
    </div>
  );
}

export function Bar({ percent, color = 'bg-brand-600' }) {
  return (
    <div className="h-2.5 w-full overflow-hidden rounded-full bg-slate-200">
      <div className={`h-full rounded-full ${color} transition-all duration-500`} style={{ width: `${Math.max(0, Math.min(100, percent))}%` }} />
    </div>
  );
}

const STATUS = {
  MATCHED: ['Matched', 'bg-emerald-50 text-emerald-700 ring-emerald-200'],
  WEAK: ['Weak gap', 'bg-amber-50 text-amber-700 ring-amber-200'],
  MISSING: ['Missing', 'bg-rose-50 text-rose-700 ring-rose-200'],
  NOT_STARTED: ['Not started', 'bg-slate-100 text-slate-600 ring-slate-200'],
  IN_PROGRESS: ['In progress', 'bg-sky-50 text-sky-700 ring-sky-200'],
  COMPLETED: ['Completed', 'bg-emerald-50 text-emerald-700 ring-emerald-200'],
};

export function StatusBadge({ status }) {
  const [text, cls] = STATUS[status] || [status, 'bg-slate-100 text-slate-600 ring-slate-200'];
  return <span className={`inline-flex rounded-full px-2.5 py-0.5 text-xs font-medium ring-1 ring-inset ${cls}`}>{text}</span>;
}

export function LevelPill({ level }) {
  return <span className="rounded-md bg-slate-100 px-2 py-0.5 text-xs font-medium text-slate-600">{LEVELS[level]}</span>;
}

export function StatCard({ label, value, tone = 'text-slate-900', hint }) {
  return (
    <div className="card">
      <div className="text-sm text-slate-500">{label}</div>
      <div className={`mt-1 text-3xl font-bold ${tone}`}>{value}</div>
      {hint && <div className="mt-1 text-xs text-slate-400">{hint}</div>}
    </div>
  );
}
