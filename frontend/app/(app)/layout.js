'use client';
import { useEffect, useState } from 'react';
import Link from 'next/link';
import { usePathname, useRouter } from 'next/navigation';
import { useAuth } from '@/lib/auth';
import { Spinner } from '@/components/ui';

const NAV = [
  { href: '/dashboard', label: 'Dashboard', icon: '📊' },
  { href: '/skills', label: 'My Skills', icon: '🧠' },
  { href: '/roles', label: 'Career Roles', icon: '💼' },
  { href: '/analysis', label: 'Gap Analysis', icon: '🔍' },
  { href: '/roadmap', label: 'Roadmap', icon: '🗺️' },
];

export default function AppLayout({ children }) {
  const { user, loading, logout } = useAuth();
  const router = useRouter();
  const pathname = usePathname();
  const [open, setOpen] = useState(false);

  useEffect(() => {
    if (!loading && !user) router.replace('/login');
  }, [user, loading, router]);
  useEffect(() => setOpen(false), [pathname]);

  if (loading || !user) return <Spinner />;

  const links = (
    <nav className="space-y-1">
      {NAV.map((n) => {
        const active = pathname === n.href;
        return (
          <Link key={n.href} href={n.href}
            className={`flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition ${
              active ? 'bg-brand-50 text-brand-700' : 'text-slate-600 hover:bg-slate-100'}`}>
            <span>{n.icon}</span>{n.label}
          </Link>
        );
      })}
    </nav>
  );

  return (
    <div className="min-h-screen lg:flex">
      <aside className="hidden w-64 shrink-0 flex-col border-r border-slate-200 bg-white p-4 lg:flex">
        <div className="mb-6 px-3 pt-2 text-xl font-bold text-brand-700">🎯 SkillGap</div>
        {links}
        <div className="mt-auto rounded-xl bg-slate-50 p-3">
          <div className="truncate text-sm font-semibold text-slate-800">{user.name}</div>
          <div className="truncate text-xs text-slate-500">{user.email}</div>
          <button onClick={logout} className="mt-2 text-xs font-semibold text-red-600 hover:underline">Log out</button>
        </div>
      </aside>

      <div className="flex-1">
        <header className="sticky top-0 z-20 flex items-center justify-between border-b border-slate-200 bg-white px-4 py-3 lg:hidden">
          <div className="font-bold text-brand-700">🎯 SkillGap</div>
          <button aria-label="Toggle menu" onClick={() => setOpen(!open)} className="btn-secondary px-3 py-1.5">{open ? '✕' : '☰'}</button>
        </header>
        {open && (
          <div className="border-b border-slate-200 bg-white p-4 lg:hidden">
            {links}
            <button onClick={logout} className="mt-3 text-sm font-semibold text-red-600">Log out</button>
          </div>
        )}
        <main className="mx-auto max-w-5xl p-4 sm:p-6 lg:p-8">{children}</main>
      </div>
    </div>
  );
}
