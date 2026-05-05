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

  useEffect(() => {
    if (!sessionId) return;
    reviewApi.get(Number(sessionId)).then(setReview).finally(() => setLoading(false));
  }, [sessionId]);

  const handlePractice = async (weaknessIds: number[]) => {
    try { const res = await reviewApi.createPractice({ weaknessIds }); router.push(`/interview/${res.sessionId}`); }
    catch { alert('创建加练失败'); }
  };

  if (loading) return <div><Navbar /><main className="max-w-4xl mx-auto px-4 py-10"><p className="text-gray-500 text-sm">加载中...</p></main></div>;
  if (!review) return <div><Navbar /><main className="max-w-4xl mx-auto px-4 py-10"><p className="text-red-400">无法加载复盘数据</p></main></div>;

  return (
    <div><Navbar />
      <main className="max-w-4xl mx-auto px-4 py-10">
        <PageHeader title={`面试复盘 #${review.sessionId}`}
          subtitle={`${review.totalQuestions} 轮面试 · ${new Date(review.createdAt).toLocaleString()}`}
          action={review.status === 'IN_PROGRESS'
            ? <button onClick={() => router.push(`/interview/${review.sessionId}`)} className="px-4 py-2 bg-yellow-600 hover:bg-yellow-500 rounded-lg text-sm font-medium transition-colors">继续面试</button>
            : <button onClick={() => router.push('/configs')} className="px-4 py-2 bg-indigo-600 hover:bg-indigo-500 rounded-lg text-sm font-medium transition-colors">再面一次</button>
          } />

        {review.weaknesses.length > 0 && (
          <div className="mb-10">
            <h2 className="text-lg font-semibold mb-4 flex items-center gap-2">🎯 薄弱知识点
              <button onClick={() => handlePractice(review.weaknesses.map(w => w.id))}
                className="text-xs px-3 py-1 bg-indigo-600 hover:bg-indigo-500 rounded transition-colors font-normal">针对加练</button>
            </h2>
            <div className="grid grid-cols-2 gap-3">
              {review.weaknesses.map((w) => (
                <div key={w.id} className="p-4 bg-gray-900 border border-red-500/20 rounded-xl">
                  <div className="flex items-center gap-2 mb-1"><span className="font-medium text-sm">{w.tag}</span>
                    <span className="text-xs px-2 py-0.5 rounded bg-red-500/20 text-red-400">{w.addressed ? '已加练' : '未解决'}</span></div>
                  <p className="text-gray-500 text-xs">{w.description}</p>
                </div>
              ))}
            </div>
          </div>
        )}

        <h2 className="text-lg font-semibold mb-4">📋 对话记录</h2>
        <div className="space-y-4">
          {review.conversations.map((conv) => (
            <div key={conv.round} className="bg-gray-900 border border-gray-800 rounded-xl overflow-hidden">
              <button onClick={() => setExpandedRound(expandedRound === conv.round ? null : conv.round)}
                className="w-full p-4 text-left flex items-start gap-4 hover:bg-gray-800/50 transition-colors">
                <span className="text-gray-500 text-sm mt-0.5 shrink-0">第{conv.round}轮</span>
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-medium mb-1">🤖 {conv.question}</p>
                  {conv.userAnswer && <p className="text-sm text-gray-400 line-clamp-2">👤 {conv.userAnswer}</p>}
                </div>
                <span className="text-gray-600 text-sm shrink-0">{expandedRound === conv.round ? '▲' : '▼'}</span>
              </button>
              {expandedRound === conv.round && (
                <div className="px-4 pb-4 border-t border-gray-800 pt-4 space-y-4">
                  <div>
                    <div className="text-xs text-gray-500 mb-2 font-medium">👤 你的回答</div>
                    <div className="p-3 bg-gray-800 rounded-lg text-sm text-gray-300 whitespace-pre-wrap">{conv.userAnswer || '（未作答）'}</div>
                  </div>
                  {conv.evaluation && (
                    <div>
                      <div className="text-xs text-gray-500 mb-2 font-medium">📝 AI 评价</div>
                      <div className="p-3 bg-blue-500/5 border border-blue-500/20 rounded-lg text-sm text-gray-300 whitespace-pre-wrap">{conv.evaluation}</div>
                    </div>
                  )}
                  {conv.correctAnswer && (
                    <div>
                      <div className="text-xs text-gray-500 mb-2 font-medium">✅ 正确答案</div>
                      <div className="p-3 bg-green-500/5 border border-green-500/20 rounded-lg text-sm text-gray-300 whitespace-pre-wrap">{conv.correctAnswer}</div>
                    </div>
                  )}
                  {review.promptTrees && review.promptTrees[conv.round - 1]?.length > 0 && (
                    <div>
                      <div className="text-xs text-gray-500 mb-2 font-medium">🌳 追问路径可视化（AI 本可追问的方向）</div>
                      <div className="p-3 bg-gray-800 rounded-lg">
                        <ul className="space-y-1.5">
                          {review.promptTrees[conv.round - 1].map((node) => (
                            <li key={node.id} className="flex items-start gap-3 text-sm text-gray-400">
                              <span className="text-xs px-1.5 py-0.5 rounded shrink-0 mt-0.5 bg-gray-700 text-gray-400">{node.questionType}</span>
                              <span>{node.question}</span>
                            </li>
                          ))}
                        </ul>
                      </div>
                    </div>
                  )}
                </div>
              )}
            </div>
          ))}
        </div>
      </main>
    </div>
  );
}
