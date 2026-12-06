'use client';
import { useEffect, useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { api, ApiError, LEVELS } from '@/lib/api';
import { EmptyState, ErrorBox, PageHeader, Ring, Spinner, StatCard, StatusBadge } from '@/components/ui';

const TABS = [['ALL', 'All'], ['MATCHED', 'Matched'], ['WEAK', 'Weak gaps'], ['MISSING', 'Missing']];

export default function AnalysisPage() {
  const router = useRouter();
  const [a, setA] = useState(null);
  const [noRole, setNoRole] = useState(false);
  const [error, setError] = useState('');
  const [tab, setTab] = useState('ALL');
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    api('/api/analysis')
      .then(setA)
      .catch((e) => (e instanceof ApiError && e.status === 400 ? setNoRole(true) : setError(e.message)));
  }, []);

  const generate = async () => {
    setBusy(true);
    setError('');
    try {
      await api('/api/roadmap/generate', { method: 'POST' });
      router.push('/roadmap');
    } catch (e) {
      setError(e.message);
      setBusy(false);
    }
  };

  if (noRole) {
    return (
      <>
        <PageHeader title="Skill Gap Analysis" />
        <EmptyState title="Select a target role first" text="The analysis compares your skills with the requirements of a role.">
          <Link href="/roles" className="btn-primary">Choose a career role</Link>
        </EmptyState>
      </>
    );
  }
  if (!a) return error ? <ErrorBox message={error} /> : <Spinner />;

  const rows = a.results.filter((r) => tab === 'ALL' || r.status === tab);
  const totalWeight = a.results.reduce((s, r) => s + r.weight, 0);

  return (
    <>
      <PageHeader title="Skill Gap Analysis" subtitle={`How your profile compares with ${a.roleName}`}>
        <Link href="/skills" className="btn-secondary">Update skills</Link>
        <button className="btn-primary" onClick={generate} disabled={busy}>{busy ? 'Generating…' : 'Generate roadmap'}</button>
      </PageHeader>
      <ErrorBox message={error} />

      <div className="mt-2 grid gap-4 lg:grid-cols-3">
        <div className="card flex flex-col items-center justify-center">
          <Ring percent={a.matchPercent} label="role match" />
        </div>
        <div className="grid grid-cols-3 gap-4 lg:col-span-2">
          <StatCard label="Matched" value={a.matched} tone="text-emerald-600" />
          <StatCard label="Weak gaps" value={a.weak} tone="text-amber-600" />
          <StatCard label="Missing" value={a.missing} tone="text-rose-600" />
          <div className="card col-span-3 text-sm text-slate-600">
            <div className="font-semibold text-slate-900">How the score is calculated</div>
            <p className="mt-1">
              Each requirement earns <code className="rounded bg-slate-100 px-1">weight × min(your level ÷ required level, 1)</code>.
              The match is the points earned divided by the total weight ({totalWeight}) of the role.
            </p>
          </div>
        </div>
      </div>

      <div className="mt-6 flex flex-wrap gap-2">
        {TABS.map(([key, label]) => (
          <button key={key} onClick={() => setTab(key)}
            className={`rounded-full px-4 py-1.5 text-sm font-medium transition ${
              tab === key ? 'bg-brand-600 text-white' : 'bg-white text-slate-600 ring-1 ring-slate-200 hover:bg-slate-50'}`}>
            {label}
          </button>
        ))}
      </div>

      <div className="card mt-3 overflow-x-auto p-0">
        <table className="w-full min-w-[560px] text-left text-sm">
          <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500">
            <tr>
              <th className="px-4 py-3">Skill</th><th className="px-4 py-3">Required</th><th className="px-4 py-3">Your level</th>
              <th className="px-4 py-3">Weight</th><th className="px-4 py-3">Points</th><th className="px-4 py-3">Status</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {rows.map((r) => (
              <tr key={r.skillId} className="hover:bg-slate-50">
                <td className="px-4 py-3"><div className="font-medium text-slate-800">{r.skillName}</div><div className="text-xs text-slate-400">{r.category}</div></td>
                <td className="px-4 py-3 text-slate-600">{LEVELS[r.requiredLevel]}</td>
                <td className="px-4 py-3 text-slate-600">{LEVELS[r.userLevel]}</td>
                <td className="px-4 py-3 text-slate-600">{r.weight}</td>
                <td className="px-4 py-3 text-slate-600">{r.contribution} / {r.weight}</td>
                <td className="px-4 py-3"><StatusBadge status={r.status} /></td>
              </tr>
            ))}
            {rows.length === 0 && <tr><td colSpan={6} className="px-4 py-8 text-center text-slate-400">Nothing in this category.</td></tr>}
          </tbody>
        </table>
      </div>
    </>
  );
}
