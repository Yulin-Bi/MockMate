'use client';

import { useEffect, useState, useRef } from 'react';
import { Navbar } from '@/components/Navbar';
import { PageHeader } from '@/components/PageHeader';
import { knowledgeApi } from '@/api/endpoints';
import type { KnowledgeResponse } from '@/types';

export default function KnowledgePage() {
  const [items, setItems] = useState<KnowledgeResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [saving, setSaving] = useState(false);
  const [crawling, setCrawling] = useState(false);
  const [showAI, setShowAI] = useState(false);
  const [extracting, setExtracting] = useState(false);
  const [extractText, setExtractText] = useState('');
  const [extractUrl, setExtractUrl] = useState('');
  const [search, setSearch] = useState('');
  const [showTemplate, setShowTemplate] = useState(false);
  const [editId, setEditId] = useState<number | null>(null);
  const fileRef = useRef<HTMLInputElement>(null);

  // Form state
  const [companyName, setCompanyName] = useState('');
  const [interviewStyle, setInterviewStyle] = useState('');
  const [commonQuestions, setCommonQuestions] = useState('');
  const [tags, setTags] = useState('');
  const [position, setPosition] = useState('');

  useEffect(() => { load(); }, []);

  const load = (company?: string) => {
    setLoading(true);
    knowledgeApi.list(company ? { company } : undefined).then(setItems).finally(() => setLoading(false));
  };

  const resetForm = () => {
    setEditId(null); setCompanyName(''); setInterviewStyle('');
    setCommonQuestions(''); setTags(''); setPosition('');
  };

  const openEdit = (item: KnowledgeResponse) => {
    setEditId(item.id); setCompanyName(item.companyName);
    setInterviewStyle(item.interviewStyle || ''); setCommonQuestions(item.commonQuestions || '[]');
    setTags(item.tags || ''); setPosition(item.position || '');
    setShowForm(true);
  };

  const handleSave = async () => {
    setSaving(true);
    try {
      const data = { companyName, interviewStyle, commonQuestions, tags, position, source: 'MANUAL' };
      if (editId) { await knowledgeApi.update(editId, data); }
      else { await knowledgeApi.create(data); }
      setShowForm(false); resetForm(); load(search);
    } catch { alert('保存失败'); }
    finally { setSaving(false); }
  };

  const handleCrawl = async () => {
    const c = prompt('输入要爬取的企业名称：');
    if (!c) return;
    setCrawling(true);
    try { await knowledgeApi.crawl({ companyName: c }); load(search); }
    catch { alert('爬取失败，请检查网络或手动录入'); }
    finally { setCrawling(false); }
  };

  const handleUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const f = e.target.files?.[0]; if (!f) return;
    try { await knowledgeApi.upload(f); load(search); }
    catch { alert('上传失败'); }
    finally { if (fileRef.current) fileRef.current.value = ''; }
  };

  const handleDelete = async (id: number) => {
    if (!confirm('确定删除？')) return;
    await knowledgeApi.delete(id); load(search);
  };

  const handleAIExtract = async () => {
    if (!extractText.trim() && !extractUrl.trim()) return;
    setExtracting(true);
    try {
      await knowledgeApi.extract({
        content: extractText.trim() || undefined,
        sourceUrl: extractUrl.trim() || undefined,
      });
      setShowAI(false); setExtractText(''); setExtractUrl('');
      load(search);
    } catch { alert('AI 提取失败，请检查 API Key 配置或重试'); }
    finally { setExtracting(false); }
  };

  const ic = "w-full px-4 py-2.5 bg-white/40 border border-white/30 rounded-xl focus:outline-none focus:border-[#0071e3]/50 focus:bg-white/60 text-[14px] text-[#1d1d1f] transition-all";
  const bc = "px-4 py-2 bg-[#0071e3] hover:bg-[#0077ed] disabled:opacity-30 disabled:cursor-not-allowed rounded-xl text-[13px] font-semibold text-white transition-all active:scale-[0.98]";
  const gb = "px-4 py-2 border border-[rgba(0,0,0,0.10)] hover:border-[rgba(0,0,0,0.18)] rounded-xl text-[13px] font-medium text-[#6e6e73] hover:text-[#1d1d1f] transition-all";

  return (
    <div><Navbar />
      <main className="max-w-5xl mx-auto px-6 py-12 relative z-10">
        <PageHeader title="企业题库" subtitle="管理面试风格与题目，支持爬取、手动录入、批量导入" action={
          <div className="flex items-center gap-2">
            <button onClick={handleCrawl} disabled={crawling} className={gb}>{crawling ? '爬取中...' : '🕷 爬取'}</button>
            <button onClick={() => setShowAI(true)} className={gb}>🤖 AI 提取</button>
            <button onClick={() => fileRef.current?.click()} className={gb}>📤 导入</button>
            <input ref={fileRef} type="file" accept=".json,.txt,.csv" onChange={handleUpload} className="hidden" />
            <button onClick={() => { resetForm(); setShowForm(!showForm); }} className={bc}>{showForm ? '取消' : '+ 录入'}</button>
          </div>
        } />

        {/* Search */}
        <div className="mb-6 flex items-center gap-3">
          <input value={search} onChange={e => { setSearch(e.target.value); load(e.target.value); }}
            placeholder="搜索企业名称..." className={`${ic} max-w-sm`} />
          <button onClick={() => setShowTemplate(!showTemplate)}
            className="text-[13px] text-[#0071e3] hover:text-[#0077ed] font-medium transition-colors">
            {showTemplate ? '收起格式' : '📋 格式说明'}
          </button>
        </div>

        {/* Format template */}
        {showTemplate && (
          <div className="glass p-5 mb-8 text-[13px] leading-relaxed">
            <h3 className="font-semibold text-[#1d1d1f] mb-3 text-[14px]">支持两种导入格式</h3>
            <div className="grid grid-cols-2 gap-6">
              <div>
                <div className="font-medium text-[#0071e3] mb-2">📝 Markdown（推荐，.md）</div>
                <pre className="text-[#6e6e73] whitespace-pre-wrap bg-[rgba(0,0,0,0.02)] p-3 rounded-xl text-[12px] leading-relaxed overflow-x-auto">{`# 字节跳动

- **岗位**: 后端开发
- **标签**: 后端, Java, 算法

## 面试风格
重视算法题，深挖项目经历，追问至底层实现。

## 常见题目

1. HashMap 的底层原理是什么？
   - 类别: Java基础
   - 难度: 中等

2. 如何设计一个 LRU 缓存？
   - 类别: 算法
   - 难度: 困难

3. 线程池的核心参数有哪些？
   - 类别: Java基础
   - 难度: 简单

# 阿里巴巴

- **岗位**: 后端开发
- **标签**: 后端, 分布式, 中间件

## 面试风格
重视项目经验和系统设计能力。

## 常见题目
- 如何设计一个秒杀系统？
- 分布式事务怎么处理？`}</pre>
              </div>
              <div>
                <div className="font-medium text-[#0071e3] mb-2">📦 JSON（程序导入，.json）</div>
                <pre className="text-[#6e6e73] whitespace-pre-wrap bg-[rgba(0,0,0,0.02)] p-3 rounded-xl text-[12px] leading-relaxed overflow-x-auto">{`[
  {
    "companyName": "字节跳动",
    "position": "后端开发",
    "tags": "后端, Java, 算法",
    "interviewStyle": "重视算法题...",
    "commonQuestions": [
      {
        "question": "HashMap底层原理？",
        "category": "Java基础",
        "difficulty": "中等"
      }
    ]
  }
]`}</pre>
              </div>
            </div>
            <p className="text-[#86868b] mt-3 pt-3 border-t border-[rgba(0,0,0,0.06)]">
              多个企业用空行隔开或每个 <code className="text-[#0071e3]"># 企业名</code> 开头。<br />
              题目用 <code className="text-[#0071e3]">- 类别:</code> 和 <code className="text-[#0071e3]">- 难度:</code> 标注（可选）。
            </p>
          </div>
        )}

        {/* Form */}
        {showForm && (
          <div className="glass-elevated p-6 mb-8 space-y-4">
            <div className="grid grid-cols-2 gap-4">
              <F label="企业名称" req><input value={companyName} onChange={e => setCompanyName(e.target.value)} className={ic} placeholder="如：字节跳动" /></F>
              <F label="岗位方向"><input value={position} onChange={e => setPosition(e.target.value)} className={ic} placeholder="如：后端开发" /></F>
            </div>
            <F label="面试风格"><textarea value={interviewStyle} onChange={e => setInterviewStyle(e.target.value)} className={ic} rows={2} placeholder="如：重视算法、深挖项目、追问较深" /></F>
            <F label="标签"><input value={tags} onChange={e => setTags(e.target.value)} className={ic} placeholder="如：后端,Java,算法" /></F>
            <F label="常见题目（JSON 格式）"><textarea value={commonQuestions} onChange={e => setCommonQuestions(e.target.value)} className={`${ic} font-mono text-[13px]`} rows={6} placeholder={'[{"question":"...","category":"算法","difficulty":"中等"}]'} /></F>
            <button onClick={handleSave} disabled={saving || !companyName} className={bc}>{saving ? '保存中...' : editId ? '更新' : '保存'}</button>
          </div>
        )}

        {/* List */}
        {loading ? <p className="text-[#86868b] text-sm">加载中...</p>
        : items.length === 0 ? (
          <div className="text-center py-20">
            <div className="text-5xl mb-5 opacity-50">🏢</div>
            <p className="text-[#6e6e73] text-[15px]">还没有题库数据</p>
            <p className="text-[#86868b] text-[13px] mt-1.5">爬取企业面经、手动录入或导入题库文件</p>
          </div>
        ) : (
          <div className="space-y-3">
            {items.map((item) => {
              let qCount = 0;
              try { qCount = JSON.parse(item.commonQuestions || '[]').length; } catch {}
              return (
                <div key={item.id} className="glass p-4 flex items-start justify-between group">
                  <button onClick={() => openEdit(item)} className="flex-1 text-left cursor-pointer">
                    <div className="flex items-center gap-2.5 mb-1.5">
                      <span className="text-[15px] font-semibold text-[#1d1d1f]">{item.companyName}</span>
                      <SourceBadge source={item.source} />
                      {item.position && <span className="text-[12px] text-[#86868b]">{item.position}</span>}
                    </div>
                    {item.interviewStyle && (
                      <p className="text-[#6e6e73] text-[13px] line-clamp-2 mb-1">{item.interviewStyle}</p>
                    )}
                    <div className="flex items-center gap-3 text-[12px] text-[#86868b]">
                      {item.tags && <span>{item.tags}</span>}
                      <span>{qCount} 题</span>
                      <span>{new Date(item.createdAt).toLocaleDateString()}</span>
                    </div>
                  </button>
                  <button onClick={(e) => { e.stopPropagation(); handleDelete(item.id); }}
                    className="text-[#86868b] hover:text-[#ff3b30] text-[13px] transition-colors opacity-0 group-hover:opacity-100 shrink-0 ml-4 mt-1">删除</button>
                </div>
              );
            })}
          </div>
        )}

        {/* AI Extract modal */}
        {showAI && (
          <div className="fixed inset-0 z-50 flex items-center justify-center" onClick={() => setShowAI(false)}>
            <div className="absolute inset-0 bg-black/20 backdrop-blur-sm" />
            <div className="glass-elevated p-8 max-w-xl w-full mx-4 relative z-10" onClick={e => e.stopPropagation()}>
              <h2 className="text-[20px] font-bold text-[#1d1d1f] mb-2">🤖 AI 提取面经</h2>
              <p className="text-[#6e6e73] text-[14px] mb-6">
                粘贴面经文本或面经链接，AI 自动提取企业、风格、题目
              </p>
              <div className="space-y-4 mb-6">
                <div>
                  <label className="block text-[13px] font-medium text-[#6e6e73] mb-2">面经链接（可选）</label>
                  <input value={extractUrl} onChange={e => setExtractUrl(e.target.value)}
                    placeholder="https://www.nowcoder.com/discuss/..." className={ic} />
                </div>
                <div>
                  <label className="block text-[13px] font-medium text-[#6e6e73] mb-2">或直接粘贴面经文本</label>
                  <textarea value={extractText} onChange={e => setExtractText(e.target.value)}
                    rows={8} placeholder="粘贴牛客/知乎/小红书上看到的面经..." className={ic} />
                </div>
              </div>
              <div className="flex gap-3">
                <button onClick={() => setShowAI(false)}
                  className="flex-1 py-2.5 border border-[rgba(0,0,0,0.10)] hover:border-[rgba(0,0,0,0.18)] rounded-xl text-[14px] font-medium text-[#6e6e73] hover:text-[#1d1d1f] transition-all">
                  取消
                </button>
                <button onClick={handleAIExtract}
                  disabled={extracting || (!extractText.trim() && !extractUrl.trim())}
                  className="flex-1 py-2.5 bg-[#0071e3] hover:bg-[#0077ed] disabled:opacity-30 disabled:cursor-not-allowed rounded-xl text-[14px] font-semibold text-white transition-all active:scale-[0.98]">
                  {extracting ? '提取中...' : 'AI 提取'}
                </button>
              </div>
            </div>
          </div>
        )}
      </main>
    </div>
  );
}

function F({ label, req, children }: { label: string; req?: boolean; children: React.ReactNode }) {
  return <div><label className="block text-[13px] font-medium text-[#6e6e73] mb-2">{label}{req && <span className="text-[#ff3b30] ml-0.5">*</span>}</label>{children}</div>;
}

function SourceBadge({ source }: { source: string }) {
  const m: Record<string, string> = { CRAWLED: '🕷 爬取', USER_UPLOAD: '📤 导入', MANUAL: '✍️ 录入' };
  return <span className="text-[10px] font-medium px-2 py-0.5 rounded-full bg-[rgba(0,0,0,0.04)] text-[#86868b]">{m[source] || source}</span>;
}
