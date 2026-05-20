import { useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { Api } from '../../lib/api';
import { Dialog } from '../ui/Dialog';
import { Button } from '../ui/Button';
import { Input, Label } from '../ui/Input';
import { Select } from '../ui/Select';
import { useAppStore } from '../../store/useAppStore';

interface Props { open: boolean; onClose: () => void }

export function OpenPositionDialog({ open, onClose }: Props) {
  const { selectedSymbol } = useAppStore();
  const [symbol, setSymbol] = useState(selectedSymbol);
  const [side, setSide] = useState<'long' | 'short'>('long');
  const [entry, setEntry] = useState('');
  const [qty, setQty] = useState('');
  const [stop, setStop] = useState('');
  const [tp, setTp] = useState('');
  const [notes, setNotes] = useState('');
  const qc = useQueryClient();

  const mutation = useMutation({
    mutationFn: () => Api.openPosition({
      symbol,
      side,
      entryPrice: Number(entry),
      quantity: Number(qty),
      stopLoss: stop ? Number(stop) : undefined,
      takeProfit: tp ? Number(tp) : undefined,
      notes: notes || undefined,
    }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['positions'] });
      qc.invalidateQueries({ queryKey: ['portfolio'] });
      onClose();
    },
  });

  return (
    <Dialog open={open} onClose={onClose} title="Open new position">
      <form className="space-y-3" onSubmit={(e) => { e.preventDefault(); mutation.mutate(); }}>
        <div className="grid grid-cols-2 gap-3">
          <div>
            <Label>Symbol</Label>
            <Input value={symbol} onChange={(e) => setSymbol(e.target.value.toUpperCase())} required />
          </div>
          <div>
            <Label>Side</Label>
            <Select value={side} options={['long', 'short']} onChange={(v) => setSide(v as 'long' | 'short')} />
          </div>
          <div>
            <Label>Entry price</Label>
            <Input type="number" step="any" value={entry} onChange={(e) => setEntry(e.target.value)} required />
          </div>
          <div>
            <Label>Quantity</Label>
            <Input type="number" step="any" value={qty} onChange={(e) => setQty(e.target.value)} required />
          </div>
          <div>
            <Label>Stop loss (optional)</Label>
            <Input type="number" step="any" value={stop} onChange={(e) => setStop(e.target.value)} />
          </div>
          <div>
            <Label>Take profit (optional)</Label>
            <Input type="number" step="any" value={tp} onChange={(e) => setTp(e.target.value)} />
          </div>
        </div>
        <div>
          <Label>Notes</Label>
          <Input value={notes} onChange={(e) => setNotes(e.target.value)} placeholder="optional" />
        </div>
        {mutation.isError && (
          <div className="text-sm text-bear">Failed: {(mutation.error as Error).message}</div>
        )}
        <div className="flex justify-end gap-2 pt-2">
          <Button type="button" variant="ghost" onClick={onClose}>Cancel</Button>
          <Button type="submit" variant="primary" disabled={mutation.isPending}>
            {mutation.isPending ? 'Opening…' : 'Open position'}
          </Button>
        </div>
      </form>
    </Dialog>
  );
}
