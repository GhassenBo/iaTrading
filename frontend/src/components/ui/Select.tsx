import { cn } from '../../lib/utils';

interface Option { label: string; value: string }

interface Props {
  value: string;
  options: (Option | string)[];
  onChange: (v: string) => void;
  className?: string;
}

export function Select({ value, options, onChange, className }: Props) {
  return (
    <select
      value={value}
      onChange={(e) => onChange(e.target.value)}
      className={cn('input cursor-pointer', className)}
    >
      {options.map((o) => {
        const opt: Option = typeof o === 'string' ? { label: o, value: o } : o;
        return <option key={opt.value} value={opt.value}>{opt.label}</option>;
      })}
    </select>
  );
}
