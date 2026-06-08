import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "MockMate - AI 模拟面试官",
  description: "开源 AI 模拟面试工具，上传简历和 JD，自定义规则，AI 面试+评价+复盘",
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="zh-CN" suppressHydrationWarning>
      <head>
        <link rel="preconnect" href="https://fonts.googleapis.com" />
        <link rel="preconnect" href="https://fonts.gstatic.com" crossOrigin="anonymous" />
        <link href="https://fonts.googleapis.com/css2?family=Inter:opsz,wght@14..32,400..700&display=swap" rel="stylesheet" />
      </head>
      <body className="font-sans antialiased min-h-screen text-[#1d1d1f]"
        style={{
          background: "linear-gradient(135deg, #f5f5f7 0%, #e8e8ed 25%, #f0f0f4 50%, #e5e5ea 75%, #f5f5f7 100%)",
          backgroundAttachment: "fixed",
        }}>
        {/* Top-left blue glow */}
        <div className="fixed pointer-events-none z-0"
          style={{
            top: "-30%", left: "-20%", width: "80%", height: "80%",
            background: "radial-gradient(ellipse, rgba(0,113,227,0.10) 0%, transparent 70%)",
          }} />
        {/* Bottom-right purple glow */}
        <div className="fixed pointer-events-none z-0"
          style={{
            bottom: "-25%", right: "-15%", width: "70%", height: "70%",
            background: "radial-gradient(ellipse, rgba(100,100,255,0.08) 0%, transparent 70%)",
          }} />
        {children}
      </body>
    </html>
  );
}
