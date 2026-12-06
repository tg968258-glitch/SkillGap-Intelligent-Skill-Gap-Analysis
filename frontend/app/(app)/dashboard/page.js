'use client';
import { useEffect, useState } from 'react';
import Link from 'next/link';
import { api, LEVELS } from '@/lib/api';
import { Bar, EmptyState, ErrorBox, PageHeader, Ring, Spinner, StatCard, StatusBadge } from '@/components/ui';

export default function Dashboard() {
  const [d, setD] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api('/api/dashboard').then(setD).catch((e) => setError(e.message));
  }, []);

  if (error) return <ErrorBox message={error} />;
  if (!d) return <Spinner />;

  if (!d.targetRoleId) {
    return (
      <>
        <PageHeader title={`Hello, ${d.userName.split(' ')[0]} 👋`} subtitle="Let’s start by choosing the career you are aiming for." />
        <EmptyState title="No target role selected" text="Pick a career role and SkillGap will compare it with your skills.">
          <Link href="/roles" className="btn-primary">Choose a career role</Link>
        </EmptyState>
      </>
    );
  }

  return (
    <>
      <PageHeader title={`Hello, ${d.userName.split(' ')[0]} 👋`} subtitle={`Your progress towards ${d.targetRoleName}`}>
        <Link href="/analysis" className="btn-secondary">View analysis</Link>
        <Link href="/roadmap" className="btn-primary">Open roadmap</Link>
      </PageHeader>

      <div className="grid gap-4 lg:grid-cols-3">
        <div className="card flex flex-col items-center justify-center lg:row-span-1">
          <Ring percent={d.matchPercent} label="role match" />
          <div className="mt-3 text-center text-sm font-semibold text-slate-800">{d.targetRoleName}</div>
          <p className="mt-1 text-center text-xs text-slate-400">Alignment with the configured skill profile, not a hiring prediction.</p>
        </div>
        <div className="grid grid-cols-2 gap-4 lg:col-span-2">
          <StatCard label="Matched skills" value={d.matched} tone="text-emerald-600" />
          <StatCard label="Weak gaps" value={d.weak} tone="text-amber-600" />
          <StatCard label="Missing skills" value={d.missing} tone="text-rose-600" />
          <StatCard label="Skills in profile" value={d.skillsKnown} tone="text-brand-600" />
        </div>
      </div>

      <div className="mt-4 grid gap-4 lg:grid-cols-2">
        <div className="card">
          <h2 className="font-semibold text-slate-900">Roadmap progress</h2>
          {d.roadmapTotal === 0 ? (
            <div className="mt-3 text-sm text-slate-500">
              No roadmap yet. <Link href="/roadmap" className="font-semibold text-brand-600 hover:underline">Generate one</Link> to get a learning order.
            </div>
          ) : (
            <>
              <div className="mt-3 flex items-end justify-between text-sm">
                <span className="text-slate-500">{d.roadmapCompleted} of {d.roadmapTotal} steps completed</span>
                <span className="font-bold text-slate-900">{d.roadmapProgress}%</span>
              </div>
              <div className="mt-2"><Bar percent={d.roadmapProgress} color="bg-emerald-500" /></div>
              <div className="mt-2 text-xs text-slate-400">{d.roadmapInProgress} in progress</div>
            </>
          )}
          <h3 className="mt-6 text-sm font-semibold text-slate-900">Up next</h3>
          {d.nextSteps.length === 0 ? (
            <p className="mt-2 text-sm text-slate-500">{d.roadmapTotal === 0 ? 'Nothing planned yet.' : 'All steps completed. 🎉'}</p>
          ) : (
            <ul className="mt-2 space-y-2">
              {d.nextSteps.map((s) => (
                <li key={s.id} className="flex items-center justify-between gap-2 rounded-xl bg-slate-50 px-3 py-2">
                  <div className="min-w-0">
                    <div className="truncate text-sm font-medium text-slate-800">{s.priority}. {s.skillName}</div>
                    <div className="truncate text-xs text-slate-500">{LEVELS[s.currentLevel]} → {LEVELS[s.targetLevel]}</div>
                  </div>
                  <StatusBadge status={s.status} />
                </li>
              ))}
            </ul>
          )}
        </div>

        <div className="card">
          <h2 className="font-semibold text-slate-900">Readiness by category</h2>
          <div className="mt-4 space-y-4">
            {d.categories.map((c) => (
              <div key={c.category}>
                <div className="mb-1 flex justify-between text-sm">
                  <span className="text-slate-600">{c.category}</span>
                  <span className="font-semibold text-slate-800">{c.percent}%</span>
                </div>
                <Bar percent={c.percent} color={c.percent >= 75 ? 'bg-emerald-500' : c.percent >= 40 ? 'bg-brand-600' : 'bg-amber-500'} />
              </div>
            ))}
          </div>
        </div>
      </div>
    </>
  );
}
