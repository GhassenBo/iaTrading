import { useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import type { Position } from '../../lib/types';
import { Api } from '../../lib/api';
import { Td, Tr } from '../ui/Table';
import { Button } from '../ui/Button';
import { Input } from '../ui/Input';
import { Badge } from '../ui/Badge';
import { formatPrice, formatPct, formatPnl, pnlColor, sideColor, formatRelative } from '../../lib/utils';
import { Save, X } from 'lucide-react';

interface Props { p: Position }

export function PositionRow({ p }: Props) {
  const qc = useQueryClient();
  const [editStop, setEditStop] = useState<string | null>(null);
  const [editTp, setEditTp] = useState<string | null>(null);

  const setStop = useMutation({
    mutationFn: (price: number) => Api.setStop(p.id, price),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['positions'] }); setEditStop(null); },
  });
  const setTp = useMutation({
    mutationFn: (price: number) => Api.setTarget(p.id, price),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['positions'] }); setEditTp(null); },
  });
  const close = useMutation({
    mutationFn: () => Api.closePosition(p.id, Number(p.currentPrice ?? p.entryPrice)),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['positions'] }); qc.invalidateQueries({ queryKey: ['portfolio'] }); },
  });

  return (
    <Tr>
      <Td>#{p.id}</Td>
      <Td className="font-semibold">{p.symbol}</Td>
      <Td className={sideColor(p.side)}>{p.side}</Td>
      <Td>{formatPrice(p.entryPrice)}</Td>
      <Td>{formatPrice(p.quantity, 6)}</Td>
      <Td>{p.currentPrice != null ? formatPrice(p.currentPrice) : '–'}</Td>
      <Td className={pnlColor(p.unrealizedPnl)}>{formatPnl(p.unrealizedPnl)}</Td>
      <Td className={pnlColor(p.unrealizedPnlPct)}>{formatPct(p.unrealizedPnlPct)}</Td>
      <Td>
        {editStop !== null ? (
          <div className="flex items-center gap-1">
            <Input className="w-24 h-7 py-0.5 text-xs" type="number" value={editStop} onChange={(e) => setEditStop(e.target.value)} autoFocus />
            <button onClick={() => setStop.mutate(Number(editStop))} className="text-bull hover:text-bull/80"><Save size={14} /></button>
            <button onClick={() => setEditStop(null)} className="text-gray-500 hover:text-gray-300"><X size={14} /></button>
          </div>
        ) : (
          <button onClick={() => setEditStop(String(p.stopLoss ?? ''))} className="text-left hover:underline">
            {p.stopLoss != null ? formatPrice(p.stopLoss) : '+ set'}
          </button>
        )}
      </Td>
      <Td>
        {editTp !== null ? (
          <div className="flex items-center gap-1">
            <Input className="w-24 h-7 py-0.5 text-xs" type="number" value={editTp} onChange={(e) => setEditTp(e.target.value)} autoFocus />
            <button onClick={() => setTp.mutate(Number(editTp))} className="text-bull hover:text-bull/80"><Save size={14} /></button>
            <button onClick={() => setEditTp(null)} className="text-gray-500 hover:text-gray-300"><X size={14} /></button>
          </div>
        ) : (
          <button onClick={() => setEditTp(String(p.takeProfit ?? ''))} className="text-left hover:underline">
            {p.takeProfit != null ? formatPrice(p.takeProfit) : '+ set'}
          </button>
        )}
      </Td>
      <Td className="text-xs text-gray-500">{formatRelative(p.entryAt)}</Td>
      <Td className="text-xs">
        <Badge className="text-gray-400 bg-gray-800/60 border-gray-700">{p.createdVia}</Badge>
      </Td>
      <Td>
        <Button variant="danger" className="text-xs py-1 px-2" onClick={() => {
          if (confirm(`Close position #${p.id}?`)) close.mutate();
        }}>Close</Button>
      </Td>
    </Tr>
  );
}
