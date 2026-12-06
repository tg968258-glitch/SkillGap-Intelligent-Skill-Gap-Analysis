'use client';
import { useEffect, useMemo, useState } from 'react';
import { api, LEVELS } from '@/lib/api';
import { EmptyState, ErrorBox, PageHeader, Spinner } from '@/components/ui';

export default function SkillsPage() {
  const [catalogue, setCatalogue] = useState(null);
  const [mine, setMine] = useState(null);
  const [error, setError] = useState('');
  const [skillId, setSkillId] = useState('');
  const [level, setLevel] = useState(2);
  const [busy, setBusy] = useState(false);
  const [filter, setFilter] = useState('');

  const load = async () => {
    try {
      const [c, m] = await Promise.all([api('/api/skills'), api('/api/me/skills')]);
      setCatalogue(c);
      setMine(m);
    } catch (e) {
      setError(e.message);
    }
  };
  useEffect(() => { load(); }, []);

  const available = useMemo(() => {
    if (!catalogue || !mine) return [];
    const have = new Set(mine.map((m) => m.skillId));
    return catalogue.filter((s) => !have.has(s.id));
  }, [catalogue, mine]);

  const grouped = useMemo(() => {
    const g = {};
    (mine || [])
      .filter((s) => s.name.toLowerCase().includes(filter.toLowerCase()))
      .forEach((s) => { (g[s.category] ||= []).push(s); });
    return g;
  }, [mine, filter]);

  const save = async (id, proficiency) => {
    setError('');
    setBusy(true);
    try {
      await api('/api/me/skills', { method: 'PUT', body: { skillId: Number(id), proficiency } });
      await load();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  };

  const add = async (e) => {
    e.preventDefault();
    if (!skillId) return;
    await save(skillId, level);
    setSkillId('');
  };

  const remove = async (id) => {
    setError('');
    try {
      await api(`/api/me/skills/${id}`, { method: 'DELETE' });
      await load();
    } catch (e) {
      setError(e.message);
    }
  };

  if (!catalogue || !mine) return error ? <ErrorBox message={error} /> : <Spinner />;

  const byCategory = available.reduce((acc, s) => { (acc[s.category] ||= []).push(s); return acc; }, {});

  return (
    <>
      <PageHeader title="My Skills" subtitle="Record what you know and how well. Be honest – the analysis is only as good as your self-assessment." />
      <ErrorBox message={error} />

      <form onSubmit={add} className="card mt-2 grid gap-3 sm:grid-cols-[1fr_auto_auto] sm:items-end">
        <div>
          <label className="label" htmlFor="skill">Add a skill</label>
          <select id="skill" className="input" value={skillId} onChange={(e) => setSkillId(e.target.value)}>
            <option value="">Select a skill…</option>
            {Object.entries(byCategory).map(([cat, list]) => (
              <optgroup key={cat} label={cat}>
                {list.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
              </optgroup>
            ))}
          </select>
        </div>
        <div>
          <label className="label" htmlFor="level">Proficiency</label>
          <select id="level" className="input" value={level} onChange={(e) => setLevel(Number(e.target.value))}>
            {[1, 2, 3].map((l) => <option key={l} value={l}>{LEVELS[l]}</option>)}
          </select>
        </div>
        <button className="btn-primary" disabled={!skillId || busy}>Add skill</button>
      </form>

      <div className="mb-3 mt-6 flex items-center justify-between gap-3">
        <h2 className="font-semibold text-slate-900">Your skills ({mine.length})</h2>
        <input className="input max-w-[200px]" placeholder="Search…" value={filter} onChange={(e) => setFilter(e.target.value)} />
      </div>

      {mine.length === 0 ? (
        <EmptyState title="No skills added yet" text="Add the skills you already have using the form above." />
      ) : (
        <div className="space-y-4">
          {Object.entries(grouped).map(([cat, list]) => (
            <div key={cat} className="card">
              <h3 className="mb-3 text-xs font-semibold uppercase tracking-wide text-slate-400">{cat}</h3>
              <ul className="divide-y divide-slate-100">
                {list.map((s) => (
                  <li key={s.skillId} className="flex flex-wrap items-center justify-between gap-2 py-2.5">
                    <span className="text-sm font-medium text-slate-800">{s.name}</span>
                    <div className="flex items-center gap-2">
                      <div className="inline-flex overflow-hidden rounded-lg border border-slate-200" role="group" aria-label={`Proficiency of ${s.name}`}>
                        {[1, 2, 3].map((l) => (
                          <button key={l} disabled={busy} onClick={() => s.proficiency !== l && save(s.skillId, l)}
                            className={`px-3 py-1 text-xs font-medium transition ${
                              s.proficiency === l ? 'bg-brand-600 text-white' : 'bg-white text-slate-600 hover:bg-slate-50'}`}>
                            {LEVELS[l]}
                          </button>
                        ))}
                      </div>
                      <button onClick={() => remove(s.skillId)} className="btn-danger px-2 py-1 text-xs" aria-label={`Remove ${s.name}`}>Remove</button>
                    </div>
                  </li>
                ))}
              </ul>
            </div>
          ))}
          {Object.keys(grouped).length === 0 && <p className="text-sm text-slate-500">No skills match “{filter}”.</p>}
        </div>
      )}
    </>
  );
}
