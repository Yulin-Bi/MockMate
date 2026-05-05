'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { Navbar } from '@/components/Navbar';
import { PageHeader } from '@/components/PageHeader';
import { configsApi } from '@/api/endpoints';
import type { InterviewConfigResponse } from '@/types';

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

  useEffect(() => { configsApi.listAll().then(setConfigs).finally(() => setLoading(false)); }, []);

  const handleCreate = async () => {
    setSaving(true);
    try { const c = await configsApi.create({ name, questionStyle, focusAreas, followUpLogic }); setConfigs([c, ...configs]); setShowForm(false); }
    finally { setSaving(false); }
  };

  const handleDelete = async (id: number) => { await configsApi.delete(id); setConfigs(configs.filter(c => c.id !== id)); };

  return (
    <div>
      <Navbar />
      <main className="max-w-6xl mx-auto px-4 py-10">
        <PageHeader title="面试配置" subtitle="自定义提问风格、考察重点、追问逻辑" action={
          <button onClick={() => setShowForm(!showForm)} className="px-4 py-2 bg-indigo-600 hover:bg-indigo-500 rounded-lg text-sm font-medium transition-colors">
            {showForm ? '取消' : '新建配置'}
          </button>
        } />

        {showForm && (
          <div className="mb-8 p-6 bg-gray-900 border border-gray-800 rounded-xl space-y-4">
            <div>
              <label className="block text-sm text-gray-400 mb-1">配置名称 *</label>
              <input value={name} onChange={e => setName(e.target.value)} className="w-full px-3 py-2 bg-gray-800 border border-gray-700 rounded-lg focus:outline-none focus:border-indigo-500 text-sm" placeholder="如：Java后端技术面" />
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-1">提问风格</label>
              <input value={questionStyle} onChange={e => setQuestionStyle(e.target.value)} className="w-full px-3 py-2 bg-gray-800 border border-gray-700 rounded-lg focus:outline-none focus:border-indigo-500 text-sm" />
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-1">考察重点（JSON数组）</label>
              <input value={focusAreas} onChange={e => setFocusAreas(e.target.value)} className="w-full px-3 py-2 bg-gray-800 border border-gray-700 rounded-lg focus:outline-none focus:border-indigo-500 text-sm font-mono" />
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-1">追问逻辑（JSON）</label>
              <input value={followUpLogic} onChange={e => setFollowUpLogic(e.target.value)} className="w-full px-3 py-2 bg-gray-800 border border-gray-700 rounded-lg focus:outline-none focus:border-indigo-500 text-sm font-mono" />
            </div>
            <button onClick={handleCreate} disabled={saving || !name} className="px-4 py-2 bg-indigo-600 hover:bg-indigo-500 disabled:opacity-50 rounded-lg text-sm font-medium transition-colors">
              {saving ? '保存中...' : '保存配置'}
            </button>
          </div>
        )}

        {loading ? <p className="text-gray-500 text-sm">加载中...</p>
        : configs.length === 0 ? (
          <div className="text-center py-16 text-gray-500">
            <div className="text-4xl mb-4">⚙️</div><p>还没有面试配置</p>
            <p className="text-sm mt-1">创建一个配置然后开始面试</p>
          </div>
        ) : (
          <div className="space-y-3">
            {configs.map((c) => (
              <div key={c.id} className="p-4 bg-gray-900 border border-gray-800 rounded-xl flex items-center justify-between">
                <div className="flex-1">
                  <div className="flex items-center gap-2 mb-1">
                    <span className="font-medium text-sm">{c.name}</span>
                    {c.active && <span className="text-xs px-2 py-0.5 rounded bg-green-500/20 text-green-400">启用</span>}
                  </div>
                  <div className="text-gray-500 text-xs">{c.questionStyle} · {c.focusAreas}</div>
                </div>
                <div className="flex items-center gap-2">
                  <button onClick={() => router.push(`/interview/new?configId=${c.id}`)} className="px-3 py-1.5 bg-indigo-600 hover:bg-indigo-500 rounded text-xs font-medium transition-colors">开始面试</button>
                  <button onClick={() => handleDelete(c.id)} className="text-gray-600 hover:text-red-400 text-sm transition-colors">删除</button>
                </div>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}
