'use client';

import Link from 'next/link';

export function Navbar() {
  return (
    <nav className="border-b border-gray-800 bg-gray-900/50 backdrop-blur sticky top-0 z-50">
      <div className="max-w-6xl mx-auto px-4 h-14 flex items-center justify-between">
        <Link href="/dashboard" className="text-lg font-bold tracking-tight">
          🎯 <span className="text-indigo-400">Mock</span>Mate
        </Link>

        <div className="flex items-center gap-6 text-sm">
          <Link href="/materials" className="text-gray-400 hover:text-white transition-colors">
            资料
          </Link>
          <Link href="/configs" className="text-gray-400 hover:text-white transition-colors">
            配置
          </Link>
          <Link href="/dashboard" className="text-gray-400 hover:text-white transition-colors">
            记录
          </Link>
          <Link href="/settings" className="text-gray-500 hover:text-indigo-400 transition-colors">
            API 设置
          </Link>
        </div>
      </div>
    </nav>
  );
}
