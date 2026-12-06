import './globals.css';
import { AuthProvider } from '@/lib/auth';

export const metadata = {
  title: 'SkillGap – Skill Gap Analysis & Learning Roadmap',
  description: 'Compare your skills with a target career role and follow a personalized learning roadmap.',
};

export default function RootLayout({ children }) {
  return (
    <html lang="en">
      <body>
        <AuthProvider>{children}</AuthProvider>
      </body>
    </html>
  );
}
