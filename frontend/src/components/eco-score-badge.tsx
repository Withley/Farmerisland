'use client';

import { cn } from '@/lib/utils';

interface EcoScoreBadgeProps {
  score: number;
  size?: 'sm' | 'md' | 'lg';
  className?: string;
}

export function EcoScoreBadge({ score, size = 'md', className }: EcoScoreBadgeProps) {
  const color =
    score >= 90 ? 'from-eco-500 to-emerald-600' :
    score >= 75 ? 'from-lime-500 to-eco-500' :
    'from-amber-400 to-orange-500';

  const sizes = {
    sm: 'h-10 w-10 text-xs',
    md: 'h-14 w-14 text-sm',
    lg: 'h-20 w-20 text-lg',
  };

  return (
    <div
      className={cn(
        'relative flex items-center justify-center rounded-full bg-gradient-to-br font-bold text-white shadow-soft',
        color,
        sizes[size],
        className
      )}
      title={`Eco Score: ${score}`}
    >
      <span>{Math.round(score)}</span>
      <span className="absolute -bottom-1 text-[8px] font-normal opacity-90">ECO</span>
    </div>
  );
}
