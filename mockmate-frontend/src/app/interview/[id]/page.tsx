'use client';

import { useEffect, useState, useRef } from 'react';
import { useRouter, useParams, useSearchParams } from 'next/navigation';
import { Navbar } from '@/components/Navbar';
import { interviewApi, materialsApi, configsApi } from '@/api/endpoints';
import type { InterviewSessionResponse, InterviewMessageDto, MaterialResponse, InterviewConfigResponse } from '@/types';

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
    const init = async () => {
      const isNew = sessionId === 'new';
      if (isNew) {
        const configId = searchParams?.get('configId');
        if (configId) setSelectedConfigId(Number(configId));
        const [m, c] = await Promise.all([materialsApi.list(), configsApi.listActive()]);
        setMaterials(m); setConfigs(c);
        setInitializing(false);
      } else if (sessionId) {
        try {
          const [msgs, hist] = await Promise.all([interviewApi.listSessions(), interviewApi.getHistory(Number(sessionId))]);
          const s = msgs.find(s => s.sessionId === Number(sessionId));
          setSession(s || null); setMessages(hist);
        } catch {}
        setInitializing(false);
      }
    };
    init();
  }, [sessionId, searchParams]);

  useEffect(() => { chatEndRef.current?.scrollIntoView({ behavior: 'smooth' }); }, [messages]);

  const startNewInterview = async () => {
    setLoading(true);
    try {
      const res = await interviewApi.start({
        configId: selectedConfigId ?? undefined,
        resumeMaterialId: selectedResumeId ?? undefined,
        jdMaterialId: selectedJdId ?? undefined,
      });
      setSession(res);
      const hist = await interviewApi.getHistory(res.sessionId);
      setMessages(hist);
      router.replace(`/interview/${res.sessionId}`);
    } finally { setLoading(false); }
  };

  const handleSubmitAnswer = async () => {
    if (!answer.trim() || !session?.sessionId) return;
    setLoading(true);
    const msg = answer;
    setAnswer('');
    setMessages(prev => [...prev, {
      id: Date.now(), round: session.currentRound, role: 'USER', type: 'ANSWER', content: msg, createdAt: new Date().toISOString()
    }]);
    try {
      const res = await interviewApi.answer(session.sessionId, { answer: msg });
      setSession(res);
      const hist = await interviewApi.getHistory(session.sessionId);
      setMessages(hist);
    } finally { setLoading(false); }
  };

  const endInterview = async () => {
    if (!session?.sessionId) return;
    await interviewApi.end(session.sessionId);
    router.push(`/review/${session.sessionId}`);
  };

  if (sessionId === 'new') {
    return (
      <div><Navbar />
        <main className="max-w-2xl mx-auto px-4 py-10">
          <h1 className="text-2xl font-bold mb-8">开始新面试</h1>
          <div className="space-y-6">
            <div>
              <label className="block text-sm text-gray-400 mb-2">面试配置</label>
              <select value={selectedConfigId ?? ''} onChange={e => setSelectedConfigId(Number(e.target.value) || null)}
                className="w-full px-3 py-2 bg-gray-800 border border-gray-700 rounded-lg text-sm">
                <option value="">使用默认配置</option>
                {configs.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
              </select>
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-2">选择简历</label>
              <select value={selectedResumeId ?? ''} onChange={e => setSelectedResumeId(Number(e.target.value) || null)}
                className="w-full px-3 py-2 bg-gray-800 border border-gray-700 rounded-lg text-sm">
                <option value="">不使用简历</option>
                {materials.filter(m => m.type === 'RESUME').map(m => <option key={m.id} value={m.id}>{m.fileName}</option>)}
              </select>
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-2">选择 JD</label>
              <select value={selectedJdId ?? ''} onChange={e => setSelectedJdId(Number(e.target.value) || null)}
                className="w-full px-3 py-2 bg-gray-800 border border-gray-700 rounded-lg text-sm">
                <option value="">不使用 JD</option>
                {materials.filter(m => m.type === 'JD').map(m => <option key={m.id} value={m.id}>{m.fileName}</option>)}
              </select>
            </div>
            <button onClick={startNewInterview} disabled={loading}
              className="w-full py-3 bg-indigo-600 hover:bg-indigo-500 disabled:opacity-50 rounded-lg font-medium transition-colors">
              {loading ? '正在生成第一个问题...' : '开始面试'}
            </button>
          </div>
        </main>
      </div>
    );
  }

  return (
    <div><Navbar />
      <main className="max-w-3xl mx-auto px-4 py-6 flex flex-col h-[calc(100vh-3.5rem-3rem)]">
        <div className="flex items-center justify-between mb-4 text-sm">
          <span className="text-gray-400">第 {session?.currentRound ?? 0} 轮</span>
          <span className={`px-2 py-0.5 rounded text-xs ${session?.status === 'IN_PROGRESS' ? 'bg-yellow-500/20 text-yellow-400' : 'bg-green-500/20 text-green-400'}`}>
            {session?.status === 'IN_PROGRESS' ? '进行中' : '已完成'}
          </span>
          <button onClick={endInterview} className="text-red-400 hover:text-red-300 text-xs">结束面试</button>
        </div>

        <div className="flex-1 overflow-y-auto space-y-4 pb-4">
          {messages.filter(m => m.type === 'QUESTION' || m.type === 'ANSWER').map((m) => (
            <div key={m.id} className={`flex ${m.role === 'USER' ? 'justify-end' : 'justify-start'}`}>
              <div className={`max-w-[80%] px-4 py-3 rounded-xl text-sm ${m.role === 'USER' ? 'bg-indigo-600 text-white rounded-br-sm' : 'bg-gray-800 text-gray-100 rounded-bl-sm'}`}>
                <div className="text-xs text-gray-300 mb-1 font-medium">{m.role === 'AI' ? '🤖 面试官' : '👤 你'}</div>
                <div className="whitespace-pre-wrap leading-relaxed">{m.content}</div>
              </div>
            </div>
          ))}
          {messages.filter(m => m.type === 'EVALUATION').map((m) => (
            <div key={m.id} className="p-4 bg-gray-800/50 border border-gray-700 rounded-xl text-sm">
              <div className="whitespace-pre-wrap leading-relaxed text-gray-300">{m.content}</div>
            </div>
          ))}
          {loading && (
            <div className="flex justify-start"><div className="px-4 py-3 bg-gray-800 rounded-xl rounded-bl-sm text-sm">
              <div className="flex gap-1"><span className="w-2 h-2 bg-gray-500 rounded-full animate-bounce" /><span className="w-2 h-2 bg-gray-500 rounded-full animate-bounce" style={{ animationDelay: '0.1s' }} /><span className="w-2 h-2 bg-gray-500 rounded-full animate-bounce" style={{ animationDelay: '0.2s' }} /></div>
            </div></div>
          )}
          <div ref={chatEndRef} />
        </div>

        {session?.status === 'IN_PROGRESS' && (
          <div className="flex gap-3 pt-4 border-t border-gray-800">
            <input value={answer} onChange={e => setAnswer(e.target.value)}
              onKeyDown={e => { if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); handleSubmitAnswer(); } }}
              placeholder="输入你的回答... (Enter 发送)" disabled={loading}
              className="flex-1 px-4 py-3 bg-gray-800 border border-gray-700 rounded-xl focus:outline-none focus:border-indigo-500 text-sm disabled:opacity-50" />
            <button onClick={handleSubmitAnswer} disabled={loading || !answer.trim()}
              className="px-6 py-3 bg-indigo-600 hover:bg-indigo-500 disabled:opacity-50 rounded-xl text-sm font-medium transition-colors">发送</button>
          </div>
        )}
      </main>
    </div>
  );
}
