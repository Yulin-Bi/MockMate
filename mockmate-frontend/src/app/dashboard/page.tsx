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
  const [showPractice, setShowPractice] = useState(false);
  const [deleting, setDeleting] = useState<number | null>(null);

  useEffect(() => {
    Promise.all([interviewApi.listSessions(), reviewApi.unresolvedWeaknesses()])
      .then(([s, w]) => { setSessions(s); setWeaknesses(w); })
      .finally(() => setLoading(false));
  }, []);

  const handleDelete = async (id: number) => {
    if (!confirm('确定要删除这条面试记录吗？')) return;
    setDeleting(id);
    try { await interviewApi.deleteSession(id); setSessions(s => s.filter(x => x.sessionId !== id)); }
    catch { alert('删除失败'); }
    finally { setDeleting(null); }
  };

  const handleStartPractice = async () => {
    try {
      const res = await reviewApi.createPractice({ weaknessIds: weaknesses.map(w => w.id) });
      setShowPractice(false);
      router.push(`/interview/${res.sessionId}`);
    } catch { alert('创建失败'); }
  };

  return (
    <div>
      <Navbar />
      <main className="max-w-5xl mx-auto px-6 py-12 relative z-10">
        <PageHeader title="控制台" subtitle="管理你的面试会话和薄弱点" />

        <div className="grid grid-cols-3 gap-5 mb-12">
          <QuickCard icon="⚙️" title="开始新面试" desc="先配置面试规则" onClick={() => router.push('/configs')} />
          <QuickCard icon="📄" title="管理资料" desc="上传简历和 JD" onClick={() => router.push('/materials')} />
          {weaknesses.length > 0 ? (
            <QuickCard icon="🎯" title="薄弱点加练" desc={`${weaknesses.length} 个未解决`} accent
              onClick={() => setShowPractice(true)} />
          ) : (
            <QuickCard icon="🎯" title="薄弱点加练" desc="暂无薄弱点" muted />
          )}
        </div>

        <div className="text-[13px] font-semibold uppercase tracking-[0.08em] text-[#86868b] mb-4 pb-2.5 border-b border-[rgba(0,0,0,0.08)]">
          面试记录
        </div>

        {loading ? (
          <p className="text-[#86868b] text-sm">加载中...</p>
        ) : sessions.length === 0 ? (
          <div className="text-center py-20">
            <div className="text-5xl mb-5 opacity-50">🎯</div>
            <p className="text-[#6e6e73] text-[15px]">还没有面试记录</p>
            <p className="text-[#86868b] text-[13px] mt-1.5">上传资料、配置规则，开始你的第一次模拟面试吧</p>
          </div>
        ) : (
          <div className="space-y-3">
            {sessions.map((s) => (
              <div key={s.sessionId} className="glass p-4 flex items-center justify-between group">
                <button onClick={() => router.push(`/review/${s.sessionId}`)}
                  className="flex items-center gap-4 flex-1 text-left cursor-pointer">
                  <div className={`w-2 h-2 rounded-full ${s.status === 'IN_PROGRESS' ? 'bg-[#ff9f0a]' : 'bg-[#34c759]'}`} />
                  <div>
                    <span className="text-[14px] font-medium text-[#1d1d1f]">面试 #{s.sessionId}</span>
                    <span className={`ml-2.5 text-[11px] font-medium px-2 py-0.5 rounded-full ${
                      s.status === 'IN_PROGRESS' ? 'bg-[rgba(255,159,10,0.12)] text-[#ff9f0a]' : 'bg-[rgba(52,199,89,0.12)] text-[#34c759]'
                    }`}>
                      {s.status === 'IN_PROGRESS' ? '进行中' : '已完成'}
                    </span>
                  </div>
                  <span className="text-[#86868b] text-[13px] ml-auto mr-4">{s.totalQuestions} 题 · {new Date(s.createdAt).toLocaleDateString()}</span>
                  <span className="text-[#86868b] group-hover:text-[#6e6e73] group-hover:translate-x-0.5 transition-all">→</span>
                </button>
                <button onClick={(e) => { e.stopPropagation(); handleDelete(s.sessionId); }}
                  disabled={deleting === s.sessionId}
                  className="text-[#86868b] hover:text-[#ff3b30] text-[13px] transition-colors opacity-0 group-hover:opacity-100 disabled:opacity-50 shrink-0">
                  {deleting === s.sessionId ? '...' : '删除'}
                </button>
              </div>
            ))}
          </div>
        )}

        {/* Practice confirmation modal */}
        {showPractice && (
          <div className="fixed inset-0 z-50 flex items-center justify-center" onClick={() => setShowPractice(false)}>
            <div className="absolute inset-0 bg-black/20 backdrop-blur-sm" />
            <div className="glass-elevated p-8 max-w-md w-full mx-4 relative z-10" onClick={e => e.stopPropagation()}>
              <h2 className="text-[20px] font-bold text-[#1d1d1f] mb-2">薄弱点加练</h2>
              <p className="text-[#6e6e73] text-[14px] mb-6">
                将针对以下 {weaknesses.length} 个薄弱知识点生成针对性面试题：
              </p>
              <div className="space-y-2 mb-8 max-h-60 overflow-y-auto">
                {weaknesses.map(w => (
                  <div key={w.id} className="flex items-center gap-3 p-3 rounded-xl bg-[rgba(0,0,0,0.03)]">
                    <div className="w-1.5 h-1.5 rounded-full bg-[#0071e3] shrink-0" />
                    <div>
                      <div className="text-[14px] font-medium text-[#1d1d1f]">{w.tag}</div>
                      {w.description && <div className="text-[12px] text-[#86868b] mt-0.5">{w.description}</div>}
                    </div>
                  </div>
                ))}
              </div>
              <div className="flex gap-3">
                <button onClick={() => setShowPractice(false)}
                  className="flex-1 py-2.5 border border-[rgba(0,0,0,0.10)] hover:border-[rgba(0,0,0,0.18)] rounded-xl text-[14px] font-medium text-[#6e6e73] hover:text-[#1d1d1f] transition-all">
                  取消
                </button>
                <button onClick={handleStartPractice}
                  className="flex-1 py-2.5 bg-[#0071e3] hover:bg-[#0077ed] rounded-xl text-[14px] font-semibold text-white transition-all active:scale-[0.98]">
                  开始加练
                </button>
              </div>
            </div>
          </div>
        )}
      </main>
    </div>
  );
}

function QuickCard({ icon, title, desc, accent, muted, onClick }: {
  icon: string; title: string; desc: string; accent?: boolean; muted?: boolean; onClick?: () => void;
}) {
  return (
    <button onClick={onClick} disabled={muted}
      className={`glass p-5 text-left cursor-pointer ${muted ? 'opacity-40 pointer-events-none' : ''} ${accent ? 'border-[rgba(0,113,227,0.20)]' : ''}`}>
      <div className="text-[26px] mb-3">{icon}</div>
      <div className="text-[14px] font-semibold text-[#1d1d1f]">{title}</div>
      <div className="text-[13px] text-[#86868b] mt-1">{desc}</div>
    </button>
  );
}
