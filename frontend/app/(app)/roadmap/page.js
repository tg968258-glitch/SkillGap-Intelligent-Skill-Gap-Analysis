'use client';
import { useCallback, useEffect, useState } from 'react';
import Link from 'next/link';
import { api, ApiError, LEVELS } from '@/lib/api';
import { Bar, EmptyState, ErrorBox, PageHeader, Spinner, StatusBadge } from '@/components/ui';

const ACTIONS = [['NOT_STARTED', 'Not started'], ['IN_PROGRESS', 'In progress'], ['COMPLETED', 'Completed']];

export default function RoadmapPage() {
  const [roadmap, setRoadmap] = useState(undefined); // undefined = loading, null = none
  const [match, setMatch] = useState(null);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [noRole, setNoRole] = useState(false);

  const loadMatch = useCallback(() => {
    api('/api/analysis').then((a) => setMatch(a.matchPercent)).catch(() => setMatch(null));
  }, []);

  useEffect(() => {
    api('/api/roadmap')
      .then((r) => { setRoadmap(r); loadMatch(); })
      .catch((e) => {
        if (e instanceof ApiError && e.status === 404) {
          setRoadmap(null);
          api('/api/analysis').catch((x) => x.status === 400 && setNoRole(true));
        } else {
          setError(e.message);
        }
      });
  }, [loadMatch]);

  const generate = async () => {
    setBusy(true);
    setError('');
    try {
      setRoadmap(await api('/api/roadmap/generate', { method: 'POST' }));
      loadMatch();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  };

  const setStatus = async (item, status) => {
    if (item.status === status) return;
    setError('');
    try {
      setRoadmap(await api(`/api/roadmap/items/${item.id}`, { method: 'PATCH', body: { status } }));
      loadMatch();
    } catch (e) {
      setError(e.message);
    }
  };

  if (roadmap === undefined) return error ? <ErrorBox message={error} /> : <Spinner />;

  if (roadmap === null) {
    return (
      <>
        <PageHeader title="Learning Roadmap" subtitle="An ordered plan built from your skill gaps and prerequisites." />
        <ErrorBox message={error} />
        <EmptyState title="No roadmap yet"
          text={noRole ? 'Select a target career role first, then generate your roadmap.' : 'Generate a personalized roadmap from your current skill gaps.'}>
          {noRole
            ? <Link href="/roles" className="btn-primary">Choose a career role</Link>
            : <button className="btn-primary" onClick={generate} disabled={busy}>{busy ? 'Generating…' : 'Generate roadmap'}</button>}
        </EmptyState>
      </>
    );
  }

  return (
    <>
      <PageHeader title="Learning Roadmap" subtitle={`Personalized plan for ${roadmap.roleName}`}>
        <button className="btn-secondary" onClick={generate} disabled={busy}>{busy ? 'Regenerating…' : 'Regenerate'}</button>
      </PageHeader>
      <ErrorBox message={error} />

      <div className="card mt-2 grid gap-4 sm:grid-cols-2">
        <div>
          <div className="flex justify-between text-sm">
            <span className="text-slate-500">{roadmap.completed} of {roadmap.total} steps completed</span>
            <span className="font-bold text-slate-900">{roadmap.progressPercent}%</span>
          </div>
          <div className="mt-2"><Bar percent={roadmap.progressPercent} color="bg-emerald-500" /></div>
        </div>
        <div className="text-sm text-slate-500">
          Current role match: <span className="text-lg font-bold text-brand-600">{match === null ? '…' : `${match}%`}</span>
          <div className="text-xs text-slate-400">Completing a step raises your skill level and updates this score.</div>
        </div>
      </div>

      {roadmap.total === 0 ? (
        <div className="mt-4"><EmptyState title="You meet every requirement 🎉" text="There are no skill gaps for this role. Try another career role." /></div>
      ) : (
        <ol className="mt-6 space-y-4">
          {roadmap.items.map((item) => (
            <li key={item.id} className={`card flex gap-4 ${item.status === 'COMPLETED' ? 'bg-emerald-50/40' : ''}`}>
              <div className={`flex h-9 w-9 shrink-0 items-center justify-center rounded-full text-sm font-bold ${
                item.status === 'COMPLETED' ? 'bg-emerald-500 text-white' : 'bg-brand-50 text-brand-700'}`}>
                {item.status === 'COMPLETED' ? '✓' : item.priority}
              </div>
              <div className="min-w-0 flex-1">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <h3 className={`font-semibold ${item.status === 'COMPLETED' ? 'text-slate-500 line-through' : 'text-slate-900'}`}>{item.skillName}</h3>
                  <StatusBadge status={item.status} />
                </div>
                <div className="mt-0.5 text-xs text-slate-500">{item.category} · {LEVELS[item.currentLevel]} → {LEVELS[item.targetLevel]}</div>
                <p className="mt-1 text-sm text-slate-600">{item.reason}</p>
                {item.resources.length > 0 && (
                  <div className="mt-2 flex flex-wrap gap-2">
                    {item.resources.map((r) => (
                      <a key={r.url} href={r.url} target="_blank" rel="noopener noreferrer"
                        className="rounded-lg bg-brand-50 px-3 py-1 text-xs font-medium text-brand-700 hover:bg-brand-100">📚 {r.title} ↗</a>
                    ))}
                  </div>
                )}
                <div className="mt-3 inline-flex overflow-hidden rounded-lg border border-slate-200" role="group" aria-label={`Status of ${item.skillName}`}>
                  {ACTIONS.map(([key, label]) => (
                    <button key={key} onClick={() => setStatus(item, key)}
                      className={`px-3 py-1.5 text-xs font-medium transition ${
                        item.status === key ? 'bg-brand-600 text-white' : 'bg-white text-slate-600 hover:bg-slate-50'}`}>
                      {label}
                    </button>
                  ))}
                </div>
              </div>
            </li>
          ))}
        </ol>
      )}
    </>
  );
}
