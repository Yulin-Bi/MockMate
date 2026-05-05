'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { Navbar } from '@/components/Navbar';
import { PageHeader } from '@/components/PageHeader';
import { interviewApi, reviewApi } from '@/api/endpoints';
import type { InterviewSessionResponse, ReviewWeakness } from '@/types';

export default function DashboardPage() {
  const router = useRouter();
  const [sessions, setSessions] = useState<InterviewSessionResponse[]>([]);
  const [weaknesses, setWeaknesses] = useState<ReviewWeakness[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([interviewApi.listSessions(), reviewApi.unresolvedWeaknesses()])
      .then(([s, w]) => { setSessions(s); setWeaknesses(w); })
      .finally(() => setLoading(false));
  }, []);

  return (
    <div>
      <Navbar />
      <main className="max-w-6xl mx-auto px-4 py-10">
        <PageHeader title="控制台" subtitle="管理你的面试会话和薄弱点" />

        <div className="grid grid-cols-3 gap-4 mb-10">
          <button onClick={() => router.push('/configs')}
            className="p-4 bg-gray-900 border border-gray-800 rounded-xl hover:border-indigo-500/50 transition-colors text-left">
            <div className="text-2xl mb-2">⚙️</div>
            <div className="font-medium text-sm">开始新面试</div>
            <div className="text-gray-500 text-xs mt-1">先配置面试规则</div>
          </button>
          <button onClick={() => router.push('/materials')}
            className="p-4 bg-gray-900 border border-gray-800 rounded-xl hover:border-indigo-500/50 transition-colors text-left">
            <div className="text-2xl mb-2">📄</div>
            <div className="font-medium text-sm">管理资料</div>
            <div className="text-gray-500 text-xs mt-1">上传简历和 JD</div>
          </button>
          {weaknesses.length > 0 && (
            <button onClick={async () => {
              try {
                const res = await reviewApi.createPractice({ weaknessIds: weaknesses.slice(0, 5).map(w => w.id) });
                router.push(`/interview/${res.sessionId}`);
              } catch {}
            }} className="p-4 bg-gray-900 border border-gray-800 rounded-xl hover:border-indigo-500/50 transition-colors text-left">
              <div className="text-2xl mb-2">🎯</div>
              <div className="font-medium text-sm">薄弱点加练</div>
              <div className="text-gray-500 text-xs mt-1">{weaknesses.length} 个未解决</div>
            </button>
          )}
        </div>

        <h2 className="text-lg font-semibold mb-4">面试记录</h2>
        {loading ? (
          <p className="text-gray-500 text-sm">加载中...</p>
        ) : sessions.length === 0 ? (
          <div className="text-center py-16 text-gray-500">
            <div className="text-4xl mb-4">🎯</div>
            <p>还没有面试记录</p>
            <p className="text-sm mt-1">上传资料、配置规则，开始你的第一次模拟面试吧</p>
          </div>
        ) : (
          <div className="space-y-3">
            {sessions.map((s) => (
              <div key={s.sessionId} onClick={() => router.push(`/review/${s.sessionId}`)}
                className="p-4 bg-gray-900 border border-gray-800 rounded-xl hover:border-gray-700 cursor-pointer transition-colors flex items-center justify-between">
                <div>
                  <div className="flex items-center gap-2">
                    <span className="font-medium text-sm">面试 #{s.sessionId}</span>
                    <span className={`text-xs px-2 py-0.5 rounded ${s.status === 'IN_PROGRESS' ? 'bg-yellow-500/20 text-yellow-400' : 'bg-green-500/20 text-green-400'}`}>
                      {s.status === 'IN_PROGRESS' ? '进行中' : '已完成'}
                    </span>
                  </div>
                  <div className="text-gray-500 text-xs mt-1">{s.totalQuestions} 题 · {new Date(s.createdAt).toLocaleDateString()}</div>
                </div>
                <span className="text-gray-600">→</span>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}
