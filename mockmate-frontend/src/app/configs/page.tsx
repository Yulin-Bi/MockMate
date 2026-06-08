'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { Navbar } from '@/components/Navbar';
import { PageHeader } from '@/components/PageHeader';
import { configsApi, knowledgeApi } from '@/api/endpoints';
import type { InterviewConfigResponse, KnowledgeResponse } from '@/types';

export default function ConfigsPage() {
  const router = useRouter();
  const [configs, setConfigs] = useState<InterviewConfigResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [name, setName] = useState('');
  const [questionStyle, setQuestionStyle] = useState('专业、温和');
  const [focusAreas, setFocusAreas] = useState('["项目深挖", "八股原理", "场景题"]');
  const [followUpLogic, setFollowUpLogic] = useState('{"trigger_on_weak_answer":true,"max_depth":3}');
  const [saving, setSaving] = useState(false);
  const [companies, setCompanies] = useState<KnowledgeResponse[]>([]);
  const [selectedCompany, setSelectedCompany] = useState('');

  useEffect(() => { configsApi.listAll().then(setConfigs).finally(() => setLoading(false)); }, []);
  useEffect(() => { knowledgeApi.listCompanies().then(setCompanies).catch(() => {}); }, []);
  const handleCreate = async () => { setSaving(true); try { const c = await configsApi.create({ name, questionStyle, focusAreas, followUpLogic }); setConfigs([c, ...configs]); setShowForm(false); } finally { setSaving(false); } };
  const handleDelete = async (id: number) => { await configsApi.delete(id); setConfigs(configs.filter(c => c.id !== id)); };

  const ic = "w-full px-4 py-2.5 bg-white/40 border border-white/30 rounded-xl focus:outline-none focus:border-[#0071e3]/50 focus:bg-white/60 text-[14px] text-[#1d1d1f] transition-all duration-200";
  const bc = "px-5 py-2 bg-[#0071e3] hover:bg-[#0077ed] disabled:opacity-30 disabled:cursor-not-allowed rounded-xl text-[13px] font-semibold text-white transition-all active:scale-[0.98]";
  const gc = "px-4 py-2 border border-[rgba(0,0,0,0.10)] hover:border-[rgba(0,0,0,0.18)] rounded-xl text-[13px] font-medium text-[#6e6e73] hover:text-[#1d1d1f] transition-all";

  return (
    <div><Navbar />
      <main className="max-w-5xl mx-auto px-6 py-12 relative z-10">
        <PageHeader title="面试配置" subtitle="自定义提问风格、考察重点、追问逻辑" action={
          <button onClick={() => setShowForm(!showForm)} className={showForm ? gc : bc}>{showForm ? '取消' : '新建配置'}</button>
        } />

        {showForm && (
          <div className="glass-elevated p-6 mb-10 space-y-5">
            <FF label="配置名称" req><input value={name} onChange={e => setName(e.target.value)} className={ic} placeholder="如：Java后端技术面" /></FF>
            {companies.length > 0 && (
              <FF label="企业风格（可选，自动填充）">
                <select value={selectedCompany} onChange={e => {
                  setSelectedCompany(e.target.value);
                  const kb = companies.find(c => String(c.id) === e.target.value);
                  if (kb) {
                    setQuestionStyle(kb.interviewStyle || '专业、温和');
                    setFocusAreas(kb.tags ? JSON.stringify(kb.tags.split(',').map(t => t.trim())) : focusAreas);
                  }
                }} className={`${ic} appearance-none cursor-pointer`}>
                  <option value="">不使用企业风格</option>
                  {companies.map(c => <option key={c.id} value={c.id}>{c.companyName}{c.position ? ' · ' + c.position : ''}</option>)}
                </select>
              </FF>
            )}
            <FF label="提问风格"><input value={questionStyle} onChange={e => setQuestionStyle(e.target.value)} className={ic} /></FF>
            <FF label="考察重点（JSON 数组）"><input value={focusAreas} onChange={e => setFocusAreas(e.target.value)} className={`${ic} font-mono text-[13px]`} /></FF>
            <FF label="追问逻辑（JSON）"><input value={followUpLogic} onChange={e => setFollowUpLogic(e.target.value)} className={`${ic} font-mono text-[13px]`} /></FF>
            <button onClick={handleCreate} disabled={saving || !name} className={bc}>{saving ? '保存中...' : '保存配置'}</button>
          </div>
        )}

        {loading ? <p className="text-[#86868b] text-sm">加载中...</p>
        : configs.length === 0 ? (
          <div className="text-center py-20">
            <div className="text-5xl mb-5 opacity-50">⚙️</div>
            <p className="text-[#6e6e73] text-[15px]">还没有面试配置</p>
            <p className="text-[#86868b] text-[13px] mt-1.5">创建一个配置然后开始面试</p>
          </div>
        ) : (
          <div className="space-y-3">
            {configs.map((c) => (
              <div key={c.id} className="glass p-4 flex items-center justify-between group">
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2.5 mb-1">
                    <span className="text-[14px] font-medium text-[#1d1d1f] truncate">{c.name}</span>
                    {c.active && <span className="text-[11px] font-medium px-2 py-0.5 rounded-full bg-[rgba(52,199,89,0.12)] text-[#34c759] shrink-0">启用</span>}
                  </div>
                  <div className="text-[#86868b] text-[13px] truncate">{c.questionStyle} · {c.focusAreas}</div>
                </div>
                <div className="flex items-center gap-2 ml-4 shrink-0">
                  <button onClick={() => router.push(`/interview/new?configId=${c.id}`)} className={bc}>开始面试</button>
                  <button onClick={() => handleDelete(c.id)} className="text-[#86868b] hover:text-[#ff3b30] text-[13px] transition-colors duration-200 opacity-0 group-hover:opacity-100">删除</button>
                </div>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}

function FF({ label, req, children }: { label: string; req?: boolean; children: React.ReactNode }) {
  return <div><label className="block text-[13px] font-medium text-[#6e6e73] mb-2">{label}{req && <span className="text-[#ff3b30] ml-0.5">*</span>}</label>{children}</div>;
}
