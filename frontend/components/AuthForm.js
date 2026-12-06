'use client';
import { useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { useAuth } from '@/lib/auth';
import { ErrorBox } from '@/components/ui';

export default function AuthForm({ mode }) {
  const isRegister = mode === 'register';
  const { login, register } = useAuth();
  const router = useRouter();
  const [form, setForm] = useState({ name: '', email: '', password: '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setError('');
    setBusy(true);
    try {
      if (isRegister) await register(form.name, form.email, form.password);
      else await login(form.email, form.password);
      router.replace('/dashboard');
    } catch (err) {
      setError(err.message);
      setBusy(false);
    }
  };

  return (
    <div className="grid min-h-screen lg:grid-cols-2">
      <div className="hidden flex-col justify-between bg-gradient-to-br from-brand-700 to-indigo-900 p-12 text-white lg:flex">
        <div className="text-2xl font-bold">🎯 SkillGap</div>
        <div>
          <h2 className="text-4xl font-bold leading-tight">Know what you’re missing.<br />Learn it in the right order.</h2>
          <p className="mt-4 max-w-md text-indigo-100">
            Compare your skills with a target job role, get a transparent match score and follow a prerequisite-aware
            learning roadmap.
          </p>
          <ul className="mt-8 space-y-2 text-sm text-indigo-100">
            <li>✓ Weighted skill-gap analysis</li>
            <li>✓ Personalized, ordered roadmap</li>
            <li>✓ Progress tracking that updates your score</li>
          </ul>
        </div>
        <p className="text-xs text-indigo-200">Poornima University · Minor Project</p>
      </div>

      <div className="flex items-center justify-center p-6">
        <form onSubmit={submit} className="w-full max-w-sm space-y-4">
          <div className="text-2xl font-bold text-brand-700 lg:hidden">🎯 SkillGap</div>
          <div>
            <h1 className="text-2xl font-bold text-slate-900">{isRegister ? 'Create your account' : 'Welcome back'}</h1>
            <p className="mt-1 text-sm text-slate-500">
              {isRegister ? 'Start analysing your skills in a minute.' : 'Sign in to continue your roadmap.'}
            </p>
          </div>
          <ErrorBox message={error} />
          {isRegister && (
            <div>
              <label className="label" htmlFor="name">Full name</label>
              <input id="name" className="input" required value={form.name} onChange={set('name')} />
            </div>
          )}
          <div>
            <label className="label" htmlFor="email">Email</label>
            <input id="email" type="email" className="input" required value={form.email} onChange={set('email')} />
          </div>
          <div>
            <label className="label" htmlFor="password">Password</label>
            <input id="password" type="password" className="input" required minLength={isRegister ? 6 : 1}
              value={form.password} onChange={set('password')} />
          </div>
          <button className="btn-primary w-full" disabled={busy}>{busy ? 'Please wait…' : isRegister ? 'Create account' : 'Sign in'}</button>
          {!isRegister && (
            <button type="button" className="btn-secondary w-full"
              onClick={() => setForm({ ...form, email: 'demo@skillgap.com', password: 'Demo@123' })}>
              Fill demo credentials
            </button>
          )}
          <p className="text-center text-sm text-slate-500">
            {isRegister ? 'Already have an account?' : 'New to SkillGap?'}{' '}
            <Link className="font-semibold text-brand-600 hover:underline" href={isRegister ? '/login' : '/register'}>
              {isRegister ? 'Sign in' : 'Create an account'}
            </Link>
          </p>
        </form>
      </div>
    </div>
  );
}
