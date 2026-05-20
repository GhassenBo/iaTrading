import { useMemo, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Api } from '../lib/api';
import { Card } from '../components/ui/Card';
import { Select } from '../components/ui/Select';
import { Button } from '../components/ui/Button';
import { Spinner } from '../components/ui/Spinner';
import { EmptyState } from '../components/ui/EmptyState';
import { OpinionCard } from '../components/opinions/OpinionCard';
import { Brain, RefreshCw } from 'lucide-react';
import { useAppStore } from '../store/useAppStore';

export function Opinions() {
  const { selectedSymbol } = useAppStore();
  const [symbolFilter, setSymbolFilter] = useState<string>('all');
  const [triggerFilter, setTriggerFilter] = useState<string>('all');
  const [directionFilter, setDirectionFilter] = useState<string>('all');
  const qc = useQueryClient();

  const symbolsQuery = useQuery({ queryKey: ['symbols'], queryFn: Api.symbols });
  const opinionsQuery = useQuery({
    queryKey: ['opinions', 'all'],
    queryFn: () => Api.opinions(undefined, 100),
    refetchInterval: 30_000,
  });

  const runMutation = useMutation({
    mutationFn: () => Api.runOpinion(selectedSymbol),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['opinions'] }),
  });

  const filtered = useMemo(() => {
    let data = opinionsQuery.data ?? [];
    if (symbolFilter !== 'all') data = data.filter(o => o.symbol === symbolFilter);
    if (triggerFilter !== 'all') data = data.filter(o => o.trigger === triggerFilter);
    if (directionFilter !== 'all') data = data.filter(o => o.direction === directionFilter);
    return data;
  }, [opinionsQuery.data, symbolFilter, triggerFilter, directionFilter]);

  return (
    <div className="p-4 space-y-4">
      <Card
        title="Filters"
        action={
          <Button variant="primary" onClick={() => runMutation.mutate()} disabled={runMutation.isPending}>
            <RefreshCw size={14} className={runMutation.isPending ? 'animate-spin' : ''} /> Run agent on {selectedSymbol}
          </Button>
        }
      >
        <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
          <div>
            <div className="label mb-1">Symbol</div>
            <Select
              value={symbolFilter}
              options={['all', ...(symbolsQuery.data ?? [])]}
              onChange={setSymbolFilter}
            />
          </div>
          <div>
            <div className="label mb-1">Trigger</div>
            <Select
              value={triggerFilter}
              options={['all', 'SCHEDULED', 'OPPORTUNITY_DETECTOR']}
              onChange={setTriggerFilter}
            />
          </div>
          <div>
            <div className="label mb-1">Direction</div>
            <Select
              value={directionFilter}
              options={['all', 'BULLISH', 'BEARISH', 'NEUTRAL']}
              onChange={setDirectionFilter}
            />
          </div>
        </div>
        {runMutation.isError && (
          <div className="text-sm text-bear mt-3">Failed: {(runMutation.error as Error).message}</div>
        )}
      </Card>

      {opinionsQuery.isLoading ? (
        <div className="flex justify-center py-12"><Spinner size={28} /></div>
      ) : filtered.length === 0 ? (
        <EmptyState icon={<Brain size={32} />} title="No opinions match the filters" />
      ) : (
        <div className="space-y-3">
          {filtered.map(o => <OpinionCard key={o.id} opinion={o} />)}
        </div>
      )}
    </div>
  );
}
