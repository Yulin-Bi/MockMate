'use client';

import { useEffect, useState } from 'react';
import { useRouter, useParams } from 'next/navigation';
import { Navbar } from '@/components/Navbar';
import { PageHeader } from '@/components/PageHeader';
import { reviewApi } from '@/api/endpoints';
import type { ReviewResponse } from '@/types';

export default function ReviewPage() {
  const router = useRouter();
  const params = useParams();
  const sessionId = params?.id as string;
  const [review, setReview] = useState<ReviewResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [expandedRound, setExpandedRound] = useState<number | null>(null);

  useEffect(() => { if (sessionId) reviewApi.get(Number(sessionId)).then(setReview).finally(() => setLoading(false)); }, [sessionId]);

  const practice = async (ids: number[]) => {
    try { const r = await reviewApi.createPractice({ weaknessIds: ids }); router.push(`/interview/${r.sessionId}`); } catch { alert('创建加练失败'); }
  };

  if (loading) return <div><Navbar /><main className="max-w-4xl mx-auto px-6 py-12 relative z-10"><p className="text-[#86868b]">加载中...</p></main></div>;
  if (!review) return <div><Navbar /><main className="max-w-4xl mx-auto px-6 py-12 relative z-10"><p className="text-[#ff3b30]">无法加载</p></main></div>;

  const btn = "px-5 py-2.5 bg-[#0071e3] hover:bg-[#0077ed] rounded-xl text-[13px] font-semibold text-white transition-all active:scale-[0.98]";
  const gbtn = "px-5 py-2.5 border border-[rgba(0,0,0,0.10)] hover:border-[rgba(0,0,0,0.18)] rounded-xl text-[13px] font-medium text-[#6e6e73] hover:text-[#1d1d1f] transition-all";
  const sec = "text-[13px] font-semibold uppercase tracking-[0.08em] text-[#86868b] mb-4 pb-2.5 border-b border-[rgba(0,0,0,0.08)]";

  return (
    <div><Navbar />
      <main className="max-w-4xl mx-auto px-6 py-12 relative z-10">
        <PageHeader title="面试复盘" subtitle={`#${review.sessionId} · ${review.totalQuestions} 轮 · ${new Date(review.createdAt).toLocaleString()}`}
          action={review.status === 'IN_PROGRESS' ? <button onClick={() => router.push(`/interview/${review.sessionId}`)} className={btn}>继续面试</button> : <button onClick={() => router.push('/configs')} className={gbtn}>再面一次</button>}
        />

        {review.weaknesses.length > 0 && (
          <div className="mb-12">
            <div className="flex items-center gap-3 mb-5">
              <h2 className="text-[17px] font-semibold text-[#1d1d1f]">薄弱知识点</h2>
              <button onClick={() => practice(review.weaknesses.map(w => w.id))} className="px-4 py-1.5 bg-[#0071e3] hover:bg-[#0077ed] rounded-full text-[12px] font-semibold text-white transition-all active:scale-[0.98]">针对加练</button>
            </div>
            <div className="grid grid-cols-2 gap-3">
              {review.weaknesses.map((w) => (
                <div key={w.id} className="glass p-4">
                  <div className="flex items-center gap-2 mb-1.5">
                    <span className="text-[14px] font-semibold text-[#1d1d1f]">{w.tag}</span>
                    <span className={`text-[11px] font-medium px-2 py-0.5 rounded-full ${w.addressed ? 'bg-[rgba(52,199,89,0.12)] text-[#34c759]' : 'bg-[rgba(255,59,48,0.10)] text-[#ff3b30]'}`}>{w.addressed ? '已加练' : '未解决'}</span>
                  </div>
                  <p className="text-[#86868b] text-[13px]">{w.description}</p>
                </div>
              ))}
            </div>
          </div>
        )}

        <div className={sec}>对话记录</div>
        <div className="space-y-3">
          {review.conversations.map((conv) => {
            const ex = expandedRound === conv.round;
            return (
              <div key={conv.round} className="glass overflow-hidden">
                <button onClick={() => setExpandedRound(ex ? null : conv.round)} className="w-full p-5 text-left flex items-start gap-4 hover:bg-[rgba(0,0,0,0.01)] transition-colors">
                  <span className="text-[#86868b] text-[13px] font-medium mt-0.5 shrink-0 w-12">第 {conv.round} 轮</span>
                  <div className="flex-1 min-w-0">
                    <p className="text-[14px] font-medium text-[#1d1d1f] mb-1 line-clamp-2">{conv.question}</p>
                    {conv.userAnswer && <p className="text-[13px] text-[#86868b] line-clamp-1">{conv.userAnswer}</p>}
                  </div>
                  <span className="text-[#86868b] text-[13px] shrink-0 mt-0.5 transition-transform duration-300" style={{ transform: ex ? 'rotate(180deg)' : 'rotate(0deg)' }}>▼</span>
                </button>
                {ex && (
                  <div className="px-5 pb-5 space-y-5">
                    <S label="你的回答"><div className="p-4 bg-[rgba(0,0,0,0.02)] rounded-xl text-[14px] text-[#6e6e73] leading-relaxed whitespace-pre-wrap">{conv.userAnswer || '（未作答）'}</div></S>
                    {conv.evaluation && <S label="AI 评价"><div className="p-4 bg-[rgba(0,113,227,0.04)] rounded-xl text-[14px] text-[#6e6e73] leading-relaxed whitespace-pre-wrap">{conv.evaluation}</div></S>}
                    {conv.correctAnswer && <S label="正确答案"><div className="p-4 bg-[rgba(52,199,89,0.06)] rounded-xl text-[14px] text-[#6e6e73] leading-relaxed whitespace-pre-wrap">{conv.correctAnswer}</div></S>}
                    {review.promptTrees && review.promptTrees[conv.round - 1]?.length > 0 && (
                      <S label="追问路径可视化">
                        <div className="p-4 bg-[rgba(0,0,0,0.02)] rounded-xl"><ul className="space-y-2">
                          {review.promptTrees[conv.round - 1].map((n) => (
                            <li key={n.id} className="flex items-start gap-3 text-[13px] text-[#86868b]">
                              <span className="text-[10px] font-medium px-2 py-0.5 rounded-full bg-[rgba(0,0,0,0.04)] text-[#6e6e73] shrink-0 mt-0.5">{n.questionType}</span>
                              <span>{n.question}</span>
                            </li>
                          ))}
                        </ul></div>
                      </S>
                    )}
                  </div>
                )}
              </div>
            );
          })}
        </div>
      </main>
    </div>
  );
}

function S({ label, children }: { label: string; children: React.ReactNode }) {
  return <div><div className="text-[11px] font-semibold text-[#86868b] uppercase tracking-[0.06em] mb-2">{label}</div>{children}</div>;
}
