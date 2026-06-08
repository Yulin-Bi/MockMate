'use client';

import { useEffect, useState, useRef } from 'react';
import { useRouter, useParams, useSearchParams } from 'next/navigation';
import { Navbar } from '@/components/Navbar';
import { interviewApi, materialsApi, configsApi } from '@/api/endpoints';
import type { InterviewSessionResponse, InterviewMessageDto, MaterialResponse, InterviewConfigResponse } from '@/types';

const sc = "w-full px-4 py-2.5 bg-white/40 border border-white/30 rounded-xl text-[14px] text-[#1d1d1f] focus:outline-none focus:border-[#0071e3]/50 transition-all appearance-none cursor-pointer";
const ic = "flex-1 px-5 py-3.5 bg-white/40 border border-white/30 rounded-2xl focus:outline-none focus:border-[#0071e3]/50 focus:bg-white/60 text-[14px] text-[#1d1d1f] placeholder:text-[#86868b]/60 disabled:opacity-50 transition-all";
const bc = "px-6 py-3.5 bg-[#0071e3] hover:bg-[#0077ed] disabled:opacity-30 disabled:cursor-not-allowed rounded-2xl text-[14px] font-semibold text-white transition-all active:scale-[0.98]";

export default function InterviewPage() {
  const router = useRouter();
  const params = useParams();
  const searchParams = useSearchParams();
  const sessionId = params?.id as string | undefined;
  const [session, setSession] = useState<InterviewSessionResponse | null>(null);
  const [messages, setMessages] = useState<InterviewMessageDto[]>([]);
  const [answer, setAnswer] = useState('');
  const [loading, setLoading] = useState(false);
  const [initializing, setInitializing] = useState(true);
  const [materials, setMaterials] = useState<MaterialResponse[]>([]);
  const [configs, setConfigs] = useState<InterviewConfigResponse[]>([]);
  const [selectedConfigId, setSelectedConfigId] = useState<number | null>(null);
  const [selectedResumeId, setSelectedResumeId] = useState<number | null>(null);
  const [selectedJdId, setSelectedJdId] = useState<number | null>(null);
  const chatEndRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    (async () => {
      if (sessionId === 'new') {
        const cid = searchParams?.get('configId'); if (cid) setSelectedConfigId(Number(cid));
        const [m, c] = await Promise.all([materialsApi.list(), configsApi.listActive()]);
        setMaterials(m); setConfigs(c); setInitializing(false);
      } else if (sessionId) {
        try { const [ms, h] = await Promise.all([interviewApi.listSessions(), interviewApi.getHistory(Number(sessionId))]); setSession(ms.find(s => s.sessionId === Number(sessionId)) || null); setMessages(h); } catch {}
        setInitializing(false);
      }
    })();
  }, [sessionId, searchParams]);

  useEffect(() => { chatEndRef.current?.scrollIntoView({ behavior: 'smooth' }); }, [messages]);

  const start = async () => {
    setLoading(true);
    try { const r = await interviewApi.start({ configId: selectedConfigId ?? undefined, resumeMaterialId: selectedResumeId ?? undefined, jdMaterialId: selectedJdId ?? undefined }); setSession(r); setMessages(await interviewApi.getHistory(r.sessionId)); router.replace(`/interview/${r.sessionId}`); }
    finally { setLoading(false); }
  };
  const submit = async () => {
    if (!answer.trim() || !session?.sessionId) return;
    setLoading(true); const m = answer; setAnswer('');
    setMessages(p => [...p, { id: Date.now(), round: session.currentRound, role: 'USER', type: 'ANSWER', content: m, createdAt: new Date().toISOString() }]);
    try { const r = await interviewApi.answer(session.sessionId, { answer: m }); setSession(r); setMessages(await interviewApi.getHistory(session.sessionId)); }
    finally { setLoading(false); }
  };
  const end = async () => { if (!session?.sessionId) return; await interviewApi.end(session.sessionId); router.push(`/review/${session.sessionId}`); };

  if (sessionId === 'new') return (
    <div><Navbar /><main className="max-w-lg mx-auto px-6 py-12 relative z-10">
      <h1 className="text-[32px] font-bold tracking-[0.02em] text-[#1d1d1f] mb-2">开始新面试</h1>
      <p className="text-[#6e6e73] text-[15px] font-medium mb-8">选择面试配置和参考资料</p>
      <div className="glass-elevated p-6 space-y-5">
        <F label="面试配置"><select value={selectedConfigId ?? ''} onChange={e => setSelectedConfigId(Number(e.target.value) || null)} className={sc}><option value="">使用默认配置</option>{configs.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}</select></F>
        <F label="选择简历"><select value={selectedResumeId ?? ''} onChange={e => setSelectedResumeId(Number(e.target.value) || null)} className={sc}><option value="">不使用简历</option>{materials.filter(m => m.type === 'RESUME').map(m => <option key={m.id} value={m.id}>{m.fileName}</option>)}</select></F>
        <F label="选择 JD"><select value={selectedJdId ?? ''} onChange={e => setSelectedJdId(Number(e.target.value) || null)} className={sc}><option value="">不使用 JD</option>{materials.filter(m => m.type === 'JD').map(m => <option key={m.id} value={m.id}>{m.fileName}</option>)}</select></F>
        <button onClick={start} disabled={loading} className="w-full py-3.5 bg-[#0071e3] hover:bg-[#0077ed] disabled:opacity-30 disabled:cursor-not-allowed rounded-2xl text-[15px] font-semibold text-white transition-all active:scale-[0.98]">{loading ? '正在生成...' : '开始面试'}</button>
      </div>
    </main></div>
  );

  const qa = messages.filter(m => m.type === 'QUESTION' || m.type === 'ANSWER');
  const ev = messages.filter(m => m.type === 'EVALUATION');

  return (
    <div><Navbar />
      <main className="max-w-3xl mx-auto px-6 py-4 flex flex-col h-[calc(100vh-3.5rem-2rem)] relative z-10">
        <div className="flex items-center justify-between mb-3 text-[13px]">
          <span className="text-[#6e6e73] font-medium">第 {session?.currentRound ?? 0} 轮</span>
          <span className={`px-2.5 py-0.5 rounded-full text-[11px] font-medium ${session?.status === 'IN_PROGRESS' ? 'bg-[rgba(255,159,10,0.12)] text-[#ff9f0a]' : 'bg-[rgba(52,199,89,0.12)] text-[#34c759]'}`}>{session?.status === 'IN_PROGRESS' ? '进行中' : '已完成'}</span>
          <button onClick={end} className="text-[#86868b] hover:text-[#ff3b30] text-[12px] font-medium transition-colors">结束面试</button>
        </div>

        <div className="flex-1 overflow-y-auto space-y-5 pb-4 scroll-smooth">
          {qa.map((m) => (
            <div key={m.id} className={`flex ${m.role === 'USER' ? 'justify-end' : 'justify-start'}`}>
              <div className={`max-w-[78%] px-5 py-3.5 rounded-2xl text-[14px] leading-relaxed ${m.role === 'USER' ? 'bg-[#0071e3] text-white rounded-br-md' : 'glass text-[#1d1d1f] rounded-bl-md'}`}>
                <div className={`text-[11px] mb-1.5 font-semibold uppercase tracking-wide ${m.role === 'USER' ? 'text-white/60' : 'text-[#0071e3]'}`}>{m.role === 'AI' ? '面试官' : '你'}</div>
                <div className="whitespace-pre-wrap">{m.content}</div>
              </div>
            </div>
          ))}
          {ev.map((m) => (
            <div key={m.id} className="glass-elevated p-5 text-[14px] leading-relaxed text-[#6e6e73] whitespace-pre-wrap">{m.content}</div>
          ))}
          {loading && (
            <div className="flex justify-start"><div className="glass px-5 py-3.5 rounded-2xl rounded-bl-md flex gap-1.5">
              <span className="w-2 h-2 bg-[#86868b] rounded-full animate-bounce" /><span className="w-2 h-2 bg-[#86868b] rounded-full animate-bounce [animation-delay:0.1s]" /><span className="w-2 h-2 bg-[#86868b] rounded-full animate-bounce [animation-delay:0.2s]" />
            </div></div>
          )}
          <div ref={chatEndRef} />
        </div>

        {session?.status === 'IN_PROGRESS' && (
          <div className="flex gap-3 pt-4">
            <input value={answer} onChange={e => setAnswer(e.target.value)} onKeyDown={e => { if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); submit(); } }} placeholder="输入你的回答... (Enter 发送)" disabled={loading} className={ic} />
            <button onClick={submit} disabled={loading || !answer.trim()} className={bc}>发送</button>
          </div>
        )}
      </main>
    </div>
  );
}

function F({ label, children }: { label: string; children: React.ReactNode }) {
  return <div><label className="block text-[13px] font-medium text-[#6e6e73] mb-2">{label}</label>{children}</div>;
}
