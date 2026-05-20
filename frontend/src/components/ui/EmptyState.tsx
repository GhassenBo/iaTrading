interface Props {
  icon?: React.ReactNode;
  title: string;
  description?: string;
}

export function EmptyState({ icon, title, description }: Props) {
  return (
    <div className="flex flex-col items-center justify-center text-center py-12 text-gray-400">
      {icon && <div className="mb-3 opacity-60">{icon}</div>}
      <div className="text-sm font-medium text-gray-300">{title}</div>
      {description && <div className="text-xs mt-1">{description}</div>}
    </div>
  );
}
