'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';

const links = [
  { href: '/dashboard', label: '控制台' },
  { href: '/materials', label: '资料' },
  { href: '/configs', label: '配置' },
  { href: '/knowledge', label: '题库' },
];

export function Navbar() {
  const pathname = usePathname();

  return (
    <nav className="sticky top-0 z-50 glass rounded-none border-b-0" style={{ borderRadius: 0 }}>
      <div className="max-w-5xl mx-auto px-6 h-14 flex items-center justify-between">
        <Link href="/dashboard" className="flex items-center gap-2.5 no-underline">
          <span className="text-lg">🎯</span>
          <span className="text-[15px] font-semibold tracking-tight text-[#1d1d1f]">
            Mock<span className="text-[#0071e3]">Mate</span>
          </span>
        </Link>

        <div className="flex items-center gap-1">
          {links.map((link) => {
            const isActive = pathname?.startsWith(link.href);
            return (
              <Link
                key={link.href}
                href={link.href}
                className={`px-3.5 py-1.5 rounded-full text-[13px] font-medium transition-all duration-200 no-underline ${
                  isActive
                    ? 'bg-[rgba(0,113,227,0.10)] text-[#0071e3]'
                    : 'text-[#6e6e73] hover:text-[#1d1d1f] hover:bg-[rgba(0,0,0,0.04)]'
                }`}
              >
                {link.label}
              </Link>
            );
          })}
          <div className="w-px h-4 bg-[rgba(0,0,0,0.10)] mx-1" />
          <Link
            href="/settings"
            className={`px-3.5 py-1.5 rounded-full text-[13px] font-medium transition-all duration-200 no-underline ${
              pathname?.startsWith('/settings')
                ? 'bg-[rgba(0,113,227,0.10)] text-[#0071e3]'
                : 'text-[#86868b] hover:text-[#6e6e73] hover:bg-[rgba(0,0,0,0.04)]'
            }`}
          >
            设置
          </Link>
        </div>
      </div>
    </nav>
  );
}
