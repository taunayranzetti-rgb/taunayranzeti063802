import type { ReactNode } from 'react';

interface CardProps {
  children: ReactNode;
  className?: string;
  onClick?: () => void;
  stagger?: number;
}

export const Card = ({ children, className = '', onClick, stagger }: CardProps) => {
  const staggerClass = stagger ? `stagger-${Math.min(stagger, 10)} animate-fade-in-up` : '';

  return (
    <div
      className={`bg-white rounded-xl shadow-md p-4 card-hover ${onClick ? 'cursor-pointer' : ''} ${staggerClass} ${className}`}
      onClick={onClick}
    >
      {children}
    </div>
  );
};
