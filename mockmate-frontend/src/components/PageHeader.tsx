export function PageHeader({
  title,
  subtitle,
  action,
}: {
  title: string;
  subtitle?: string;
  action?: React.ReactNode;
}) {
  return (
    <div className="flex items-end justify-between mb-10">
      <div className="relative z-10">
        <h1 className="text-[32px] font-bold tracking-[0.02em] text-[#1d1d1f] leading-tight">
          {title}
        </h1>
        {subtitle && (
          <p className="text-[15px] text-[#6e6e73] mt-1.5 font-medium">
            {subtitle}
          </p>
        )}
      </div>
      {action && <div className="relative z-10">{action}</div>}
    </div>
  );
}
