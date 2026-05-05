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

  const loadMaterials = () => {
    materialsApi.list().then(setMaterials).finally(() => setLoading(false));
  };

  const handleUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setUploading(true);
    try { await materialsApi.upload(uploadType, file); loadMaterials(); }
    catch { alert('上传失败'); }
    finally { setUploading(false); if (fileInputRef.current) fileInputRef.current.value = ''; }
  };

  const handleDelete = async (id: number) => { await materialsApi.delete(id); loadMaterials(); };

  return (
    <div>
      <Navbar />
      <main className="max-w-6xl mx-auto px-4 py-10">
        <PageHeader title="资料管理" subtitle="上传简历和岗位描述（JD）" action={
          <div className="flex items-center gap-3">
            <select value={uploadType} onChange={e => setUploadType(e.target.value as 'RESUME' | 'JD')}
              className="px-3 py-2 bg-gray-800 border border-gray-700 rounded-lg text-sm">
              <option value="RESUME">上传简历</option>
              <option value="JD">上传 JD</option>
            </select>
            <button onClick={() => fileInputRef.current?.click()} disabled={uploading}
              className="px-4 py-2 bg-indigo-600 hover:bg-indigo-500 disabled:opacity-50 rounded-lg text-sm font-medium transition-colors">
              {uploading ? '上传中...' : '上传文件'}
            </button>
            <input ref={fileInputRef} type="file" accept=".pdf,.txt,.doc,.docx" onChange={handleUpload} className="hidden" />
          </div>
        } />

        {loading ? <p className="text-gray-500 text-sm">加载中...</p>
        : materials.length === 0 ? (
          <div className="text-center py-16 text-gray-500">
            <div className="text-4xl mb-4">📄</div><p>还没有上传任何资料</p>
            <p className="text-sm mt-1">上传简历和 JD 让 AI 精准出题</p>
          </div>
        ) : (
          <div className="space-y-3">
            {materials.map((m) => (
              <div key={m.id} className="p-4 bg-gray-900 border border-gray-800 rounded-xl flex items-center justify-between">
                <div>
                  <div className="flex items-center gap-2">
                    <span className="font-medium text-sm">{m.fileName}</span>
                    <span className={`text-xs px-2 py-0.5 rounded ${m.type === 'RESUME' ? 'bg-blue-500/20 text-blue-400' : 'bg-purple-500/20 text-purple-400'}`}>
                      {m.type === 'RESUME' ? '简历' : 'JD'}
                    </span>
                  </div>
                  {m.summary && <p className="text-gray-500 text-xs mt-1 line-clamp-1">{m.summary}</p>}
                </div>
                <button onClick={() => handleDelete(m.id)} className="text-gray-600 hover:text-red-400 text-sm transition-colors">删除</button>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}
