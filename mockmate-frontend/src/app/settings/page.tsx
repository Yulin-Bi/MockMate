'use client';

import { useEffect, useState } from 'react';
import { Navbar } from '@/components/Navbar';
import { PageHeader } from '@/components/PageHeader';
import { configApi } from '@/api/endpoints';
import type { AppConfigResponse } from '@/types';

export default function SettingsPage() {
  const [saved, setSaved] = useState<AppConfigResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [providerName, setProviderName] = useState('deepseek');
  const [apiKeyValue, setApiKeyValue] = useState('');
  const [baseUrl, setBaseUrl] = useState('https://api.deepseek.com');
  const [modelName, setModelName] = useState('deepseek-chat');

  useEffect(() => {
    configApi.get()
      .then(c => { setSaved(c); setProviderName(c.providerName); setBaseUrl(c.baseUrl || ''); setModelName(c.modelName || ''); })
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  const handleSave = async () => {
    setSaving(true);
    try {
      const res = await configApi.save({ providerName, apiKeyValue, baseUrl, modelName });
      setSaved(res);
      alert('保存成功！');
    } catch { alert('保存失败'); }
    finally { setSaving(false); }
  };

  return (
    <div><Navbar />
      <main className="max-w-xl mx-auto px-4 py-10">
        <PageHeader title="⚙️ API 设置" subtitle="配置大模型 API Key（支持 OpenAI 兼容格式）" />

        {loading ? <p className="text-gray-500 text-sm">加载中...</p> : (
          <div className="space-y-4">
            <div>
              <label className="block text-sm text-gray-400 mb-2">供应商名称</label>
              <input value={providerName} onChange={e => setProviderName(e.target.value)}
                className="w-full px-3 py-2 bg-gray-800 border border-gray-700 rounded-lg focus:outline-none focus:border-indigo-500 text-sm" />
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-2">API Key</label>
              <input type="password" value={apiKeyValue} onChange={e => setApiKeyValue(e.target.value)}
                placeholder={saved ? '留空则保留原 Key' : 'sk-xxxxxxxx'}
                className="w-full px-3 py-2 bg-gray-800 border border-gray-700 rounded-lg focus:outline-none focus:border-indigo-500 text-sm font-mono" />
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-2">Base URL</label>
              <input value={baseUrl} onChange={e => setBaseUrl(e.target.value)}
                className="w-full px-3 py-2 bg-gray-800 border border-gray-700 rounded-lg focus:outline-none focus:border-indigo-500 text-sm font-mono" />
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-2">模型名称</label>
              <input value={modelName} onChange={e => setModelName(e.target.value)}
                className="w-full px-3 py-2 bg-gray-800 border border-gray-700 rounded-lg focus:outline-none focus:border-indigo-500 text-sm" />
            </div>

            <div className="p-3 bg-gray-900 border border-gray-800 rounded-lg text-xs text-gray-500 space-y-1">
              <p className="text-gray-400 font-medium mb-2">常用配置参考：</p>
              <p>DeepSeek: baseUrl=<code className="text-indigo-400">https://api.deepseek.com</code> model=<code className="text-indigo-400">deepseek-chat</code></p>
              <p>OpenAI: baseUrl=<code className="text-indigo-400">https://api.openai.com/v1</code> model=<code className="text-indigo-400">gpt-4o-mini</code></p>
              <p>通义千问: baseUrl=<code className="text-indigo-400">https://dashscope.aliyuncs.com/compatible-mode/v1</code> model=<code className="text-indigo-400">qwen-turbo</code></p>
              <p>Moonshot: baseUrl=<code className="text-indigo-400">https://api.moonshot.cn/v1</code> model=<code className="text-indigo-400">moonshot-v1-8k</code></p>
              <p>Ollama 本地: baseUrl=<code className="text-indigo-400">http://localhost:11434/v1</code> model=<code className="text-indigo-400">llama3</code></p>
            </div>

            <button onClick={handleSave} disabled={saving || (!apiKeyValue && !saved)}
              className="w-full py-3 bg-indigo-600 hover:bg-indigo-500 disabled:opacity-50 rounded-lg font-medium transition-colors">
              {saving ? '保存中...' : saved ? '更新配置' : '保存配置'}
            </button>
          </div>
        )}
      </main>
    </div>
  );
}
