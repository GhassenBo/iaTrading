import { cn } from '../../lib/utils';

interface CardProps {
  title?: React.ReactNode;
  action?: React.ReactNode;
  children: React.ReactNode;
  className?: string;
  bodyClassName?: string;
}

export function Card({ title, action, children, className, bodyClassName }: CardProps) {
  return (
    <div className={cn('card overflow-hidden', className)}>
      {(title || action) && (
        <div className="flex items-center justify-between border-b border-gray-800 px-4 py-2.5">
          {title && <div className="text-sm font-semibold text-gray-200">{title}</div>}
          {action && <div>{action}</div>}
        </div>
      )}
      <div className={cn('p-4', bodyClassName)}>{children}</div>
    </div>
  );
}
