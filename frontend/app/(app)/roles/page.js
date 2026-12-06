'use client';
import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { api, LEVELS } from '@/lib/api';
import { useAuth } from '@/lib/auth';
import { Bar, ErrorBox, PageHeader, Spinner } from '@/components/ui';

export default function RolesPage() {
  const { user, refreshUser } = useAuth();
  const router = useRouter();
  const [roles, setRoles] = useState(null);
  const [match, setMatch] = useState({});
  const [details, setDetails] = useState({});
  const [open, setOpen] = useState(null);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState(null);

  useEffect(() => {
    (async () => {
      try {
        const list = await api('/api/roles');
        setRoles(list);
        const results = await Promise.all(list.map((r) => api(`/api/analysis?roleId=${r.id}`)));
        setMatch(Object.fromEntries(results.map((a) => [a.roleId, a.matchPercent])));
      } catch (e) {
        setError(e.message);
      }
    })();
  }, []);

  const toggle = async (id) => {
    if (open === id) return setOpen(null);
    setOpen(id);
    if (!details[id]) {
      try {
        const d = await api(`/api/roles/${id}`);
        setDetails((prev) => ({ ...prev, [id]: d }));
      } catch (e) {
        setError(e.message);
      }
    }
  };

  const select = async (id) => {
    setBusyId(id);
    setError('');
    try {
      await api('/api/me/target-role', { method: 'PUT', body: { roleId: id } });
      await refreshUser();
      router.push('/analysis');
    } catch (e) {
      setError(e.message);
      setBusyId(null);
    }
  };

  if (!roles) return error ? <ErrorBox message={error} /> : <Spinner />;

  return (
    <>
      <PageHeader title="Career Roles" subtitle="Choose the role you are preparing for. The match shown is based on your current skill profile." />
      <ErrorBox message={error} />
      <div className="mt-2 grid gap-4 md:grid-cols-2">
        {roles.map((r) => {
          const isTarget = user.targetRoleId === r.id;
          const pct = match[r.id];
          const d = details[r.id];
          return (
            <div key={r.id} className={`card flex flex-col ${isTarget ? 'ring-2 ring-brand-500' : ''}`}>
              <div className="flex items-start justify-between gap-2">
                <h3 className="font-semibold text-slate-900">{r.name}</h3>
                {isTarget && <span className="rounded-full bg-brand-50 px-2.5 py-0.5 text-xs font-semibold text-brand-700">Target role</span>}
              </div>
              <p className="mt-1 text-sm text-slate-500">{r.description}</p>
              <div className="mt-4">
                <div className="mb-1 flex justify-between text-xs text-slate-500">
                  <span>{r.skillCount} required skills</span>
                  <span className="font-semibold text-slate-700">{pct === undefined ? '…' : `${pct}% match`}</span>
                </div>
                <Bar percent={pct || 0} />
              </div>

              {open === r.id && (
                <div className="mt-4 overflow-x-auto">
                  {!d ? <Spinner label="Loading requirements…" /> : (
                    <table className="w-full text-left text-sm">
                      <thead className="text-xs uppercase text-slate-400">
                        <tr><th className="py-1 pr-2">Skill</th><th className="py-1 pr-2">Needs</th><th className="py-1">Importance</th></tr>
                      </thead>
                      <tbody className="divide-y divide-slate-100">
                        {d.requirements.map((q) => (
                          <tr key={q.skillId}>
                            <td className="py-1.5 pr-2 font-medium text-slate-700">{q.skillName}</td>
                            <td className="py-1.5 pr-2 text-slate-500">{LEVELS[q.requiredLevel]}</td>
                            <td className="py-1.5 text-slate-500">{'★'.repeat(q.weight)}<span className="text-slate-200">{'★'.repeat(5 - q.weight)}</span></td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  )}
                </div>
              )}

              <div className="mt-auto flex gap-2 pt-4">
                <button className="btn-secondary flex-1" onClick={() => toggle(r.id)}>{open === r.id ? 'Hide skills' : 'View skills'}</button>
                <button className="btn-primary flex-1" disabled={busyId === r.id} onClick={() => select(r.id)}>
                  {isTarget ? 'Analyse again' : busyId === r.id ? 'Saving…' : 'Select role'}
                </button>
              </div>
            </div>
          );
        })}
      </div>
    </>
  );
}
