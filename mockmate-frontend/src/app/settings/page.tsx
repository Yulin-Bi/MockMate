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
    try { const res = await configApi.save({ providerName, apiKeyValue, baseUrl, modelName }); setSaved(res); alert('保存成功！'); }
    catch { alert('保存失败'); }
    finally { setSaving(false); }
  };

  const ic = "w-full px-4 py-2.5 bg-white/40 border border-white/30 rounded-xl focus:outline-none focus:border-[#0071e3]/50 focus:bg-white/60 text-[14px] text-[#1d1d1f] placeholder:text-[#86868b]/60 transition-all duration-200";

  return (
    <div><Navbar />
      <main className="max-w-lg mx-auto px-6 py-12 relative z-10">
        <PageHeader title="API 设置" subtitle="配置大模型 API（兼容 OpenAI 格式）" />

        {loading ? <p className="text-[#86868b] text-sm">加载中...</p> : (
          <div className="glass-elevated p-6 space-y-5">
            <F label="供应商名称"><input value={providerName} onChange={e => setProviderName(e.target.value)} className={ic} /></F>
            <F label="API Key">
              <input type="password" value={apiKeyValue} onChange={e => setApiKeyValue(e.target.value)}
                placeholder={saved ? '留空则保留原 Key' : 'sk-xxxxxxxx'} className={`${ic} font-mono text-[13px]`} />
            </F>
            <F label="Base URL"><input value={baseUrl} onChange={e => setBaseUrl(e.target.value)} className={`${ic} font-mono text-[13px]`} /></F>
            <F label="模型名称"><input value={modelName} onChange={e => setModelName(e.target.value)} className={ic} /></F>

            <div className="p-4 rounded-xl bg-[rgba(0,0,0,0.02)] border border-[rgba(0,0,0,0.06)] text-[12px] text-[#86868b] space-y-1 leading-relaxed">
              <p className="text-[#6e6e73] font-medium mb-2 text-[13px]">常用配置参考：</p>
              <Ref name="DeepSeek" url="https://api.deepseek.com" model="deepseek-chat" />
              <Ref name="OpenAI" url="https://api.openai.com/v1" model="gpt-4o-mini" />
              <Ref name="通义千问" url="https://dashscope.aliyuncs.com/compatible-mode/v1" model="qwen-turbo" />
              <Ref name="Moonshot" url="https://api.moonshot.cn/v1" model="moonshot-v1-8k" />
              <Ref name="Ollama" url="http://localhost:11434/v1" model="llama3" />
            </div>

            <button onClick={handleSave} disabled={saving || (!apiKeyValue && !saved)}
              className="w-full py-3 bg-[#0071e3] hover:bg-[#0077ed] disabled:opacity-30 disabled:cursor-not-allowed rounded-xl text-[14px] font-semibold text-white transition-all duration-200 active:scale-[0.98]">
              {saving ? '保存中...' : saved ? '更新配置' : '保存配置'}
            </button>
          </div>
        )}
      </main>
    </div>
  );
}

function F({ label, children }: { label: string; children: React.ReactNode }) {
  return <div><label className="block text-[13px] font-medium text-[#6e6e73] mb-2">{label}</label>{children}</div>;
}
function Ref({ name, url, model }: { name: string; url: string; model: string }) {
  return <p><span className="text-[#6e6e73]">{name}：</span>url=<code className="text-[#0071e3]">{url}</code> model=<code className="text-[#0071e3]">{model}</code></p>;
}
