'use client';

import { useEffect, useState, useRef } from 'react';
import { Navbar } from '@/components/Navbar';
import { PageHeader } from '@/components/PageHeader';
import { materialsApi } from '@/api/endpoints';
import type { MaterialResponse } from '@/types';

export default function MaterialsPage() {
  const [materials, setMaterials] = useState<MaterialResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [uploading, setUploading] = useState(false);
  const fileInputRef = useRef<HTMLInputElement>(null);
  const [uploadType, setUploadType] = useState<'RESUME' | 'JD'>('RESUME');

  useEffect(() => { loadMaterials(); }, []);
  const loadMaterials = () => { materialsApi.list().then(setMaterials).finally(() => setLoading(false)); };
  const handleUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0]; if (!file) return;
    setUploading(true); try { await materialsApi.upload(uploadType, file); loadMaterials(); } catch { alert('上传失败'); }
    finally { setUploading(false); if (fileInputRef.current) fileInputRef.current.value = ''; }
  };
  const handleDelete = async (id: number) => { await materialsApi.delete(id); loadMaterials(); };

  const sc = "px-4 py-2 bg-white/40 border border-white/30 rounded-xl text-[13px] text-[#1d1d1f] focus:outline-none focus:border-[#0071e3]/50 transition-all appearance-none cursor-pointer";
  const bc = "px-5 py-2 bg-[#0071e3] hover:bg-[#0077ed] disabled:opacity-30 disabled:cursor-not-allowed rounded-xl text-[13px] font-semibold text-white transition-all active:scale-[0.98]";

  return (
    <div><Navbar />
      <main className="max-w-5xl mx-auto px-6 py-12 relative z-10">
        <PageHeader title="资料管理" subtitle="上传简历和岗位描述（JD）" action={
          <div className="flex items-center gap-3">
            <select value={uploadType} onChange={e => setUploadType(e.target.value as 'RESUME' | 'JD')} className={sc}>
              <option value="RESUME">上传简历</option><option value="JD">上传 JD</option>
            </select>
            <button onClick={() => fileInputRef.current?.click()} disabled={uploading} className={bc}>{uploading ? '上传中...' : '上传文件'}</button>
            <input ref={fileInputRef} type="file" accept=".pdf,.txt,.doc,.docx" onChange={handleUpload} className="hidden" />
          </div>
        } />

        {loading ? <p className="text-[#86868b] text-sm">加载中...</p>
        : materials.length === 0 ? (
          <div className="text-center py-20">
            <div className="text-5xl mb-5 opacity-50">📄</div>
            <p className="text-[#6e6e73] text-[15px]">还没有上传任何资料</p>
            <p className="text-[#86868b] text-[13px] mt-1.5">上传简历和 JD 让 AI 精准出题</p>
          </div>
        ) : (
          <div className="space-y-3">
            {materials.map((m) => (
              <div key={m.id} className="glass p-4 flex items-center justify-between group">
                <div>
                  <div className="flex items-center gap-2.5">
                    <span className="text-[14px] font-medium text-[#1d1d1f]">{m.fileName}</span>
                    <span className={`text-[11px] font-medium px-2 py-0.5 rounded-full ${m.type === 'RESUME' ? 'bg-[rgba(0,113,227,0.08)] text-[#0071e3]' : 'bg-[rgba(175,82,222,0.08)] text-[#af52de]'}`}>{m.type === 'RESUME' ? '简历' : 'JD'}</span>
                  </div>
                  {m.summary && <p className="text-[#86868b] text-[13px] mt-1 line-clamp-1">{m.summary}</p>}
                </div>
                <button onClick={() => handleDelete(m.id)} className="text-[#86868b] hover:text-[#ff3b30] text-[13px] transition-colors duration-200 opacity-0 group-hover:opacity-100">删除</button>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}
