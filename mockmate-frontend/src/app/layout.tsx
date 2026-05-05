import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "MockMate - AI 模拟面试官",
  description: "开源 AI 模拟面试工具，上传简历和 JD，自定义规则，AI 面试+评价+复盘",
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="zh-CN" suppressHydrationWarning>
      <body className="bg-gray-950 text-gray-100 min-h-screen">{children}</body>
    </html>
  );
}
