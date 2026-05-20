import { clsx, type ClassValue } from 'clsx';
import { twMerge } from 'tailwind-merge';
import { formatDistanceToNow, format, parseISO } from 'date-fns';

export function cn(...inputs: ClassValue[]): string {
  return twMerge(clsx(inputs));
}

export function toNum(v: number | string | null | undefined): number {
  if (v === null || v === undefined) return 0;
  return typeof v === 'string' ? Number(v) : v;
}

export function formatPrice(v: number | string | null | undefined, fixed = 2): string {
  const n = toNum(v);
  if (!Number.isFinite(n)) return '–';
  if (Math.abs(n) >= 1000) return n.toLocaleString('en-US', { minimumFractionDigits: fixed, maximumFractionDigits: fixed });
  if (Math.abs(n) >= 1) return n.toFixed(fixed);
  return n.toFixed(6);
}

export function formatPct(v: number | string | null | undefined, fixed = 2): string {
  const n = toNum(v);
  if (!Number.isFinite(n)) return '–';
  return `${n >= 0 ? '+' : ''}${n.toFixed(fixed)}%`;
}

export function formatPnl(v: number | string | null | undefined): string {
  const n = toNum(v);
  if (!Number.isFinite(n)) return '–';
  return `${n >= 0 ? '+' : ''}${n.toFixed(4)}`;
}

export function formatRelative(iso: string | null | undefined): string {
  if (!iso) return '–';
  try {
    return formatDistanceToNow(parseISO(iso), { addSuffix: true });
  } catch {
    return iso;
  }
}

export function formatShort(iso: string | null | undefined): string {
  if (!iso) return '–';
  try {
    return format(parseISO(iso), 'MMM d HH:mm');
  } catch {
    return iso;
  }
}

export function pnlColor(v: number | string | null | undefined): string {
  const n = toNum(v);
  if (!Number.isFinite(n) || n === 0) return 'text-gray-300';
  return n > 0 ? 'text-bull' : 'text-bear';
}

export function directionColor(d: string | null | undefined): string {
  switch ((d || '').toUpperCase()) {
    case 'BULLISH': return 'text-bull bg-bull/10 border-bull/30';
    case 'BEARISH': return 'text-bear bg-bear/10 border-bear/30';
    default: return 'text-warning bg-warning/10 border-warning/30';
  }
}

export function levelColor(level: string | null | undefined): string {
  switch ((level || '').toUpperCase()) {
    case 'ACTION': return 'text-bear bg-bear/15 border-bear/40';
    case 'SIGNAL': return 'text-warning bg-warning/15 border-warning/40';
    case 'INFO':   return 'text-brand bg-brand/15 border-brand/40';
    default: return 'text-gray-300 bg-gray-700/20 border-gray-600';
  }
}

export function sideColor(side: string | null | undefined): string {
  return (side || '').toUpperCase() === 'LONG' ? 'text-bull' : 'text-bear';
}

export function sentimentColor(s: string | null | undefined): string {
  switch ((s || '').toUpperCase()) {
    case 'BULLISH': return 'text-bull bg-bull/10';
    case 'BEARISH': return 'text-bear bg-bear/10';
    default: return 'text-gray-300 bg-gray-700/20';
  }
}
