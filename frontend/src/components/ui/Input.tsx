import { cn } from '../../lib/utils';

interface Props extends React.InputHTMLAttributes<HTMLInputElement> {}

export function Input({ className, ...rest }: Props) {
  return <input className={cn('input', className)} {...rest} />;
}

export function Label({ children, htmlFor }: { children: React.ReactNode; htmlFor?: string }) {
  return <label className="label block mb-1" htmlFor={htmlFor}>{children}</label>;
}
