import { useEffect, useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Api } from '../lib/api';
import { Card } from '../components/ui/Card';
import { Select } from '../components/ui/Select';
import { Badge } from '../components/ui/Badge';
import { EmptyState } from '../components/ui/EmptyState';
import { Spinner } from '../components/ui/Spinner';
import { Bell } from 'lucide-react';
import { cn, formatRelative, levelColor } from '../lib/utils';
import { useSse } from '../hooks/useSse';
import type { AlertLog } from '../lib/types';

export function Alerts() {
  const [level, setLevel] = useState('all');
  const [symbol, setSymbol] = useState('all');
  const qc = useQueryClient();

  const symbolsQuery = useQuery({ queryKey: ['symbols'], queryFn: Api.symbols });
  const alertsQuery = useQuery({
    queryKey: ['alerts', level, symbol],
    queryFn: () => Api.alerts({
      level: level !== 'all' ? level : undefined,
      symbol: symbol !== 'all' ? symbol : undefined,
      limit: 100,
    }),
    refetchInterval: 30_000,
  });

  const live = useSse<AlertLog>('alerts', 'alert');
  useEffect(() => {
    if (live) qc.invalidateQueries({ queryKey: ['alerts'] });
  }, [live, qc]);

  return (
    <div className="p-4 space-y-4">
      <Card title="Live alerts feed">
        <div className="grid grid-cols-2 gap-3 mb-3">
          <div>
            <div className="label mb-1">Level</div>
            <Select value={level} options={['all', 'INFO', 'SIGNAL', 'ACTION']} onChange={setLevel} />
          </div>
          <div>
            <div className="label mb-1">Symbol</div>
            <Select value={symbol} options={['all', ...(symbolsQuery.data ?? [])]} onChange={setSymbol} />
          </div>
        </div>

        {alertsQuery.isLoading ? (
          <div className="flex justify-center py-8"><Spinner /></div>
        ) : (alertsQuery.data?.length ?? 0) === 0 ? (
          <EmptyState icon={<Bell size={32} />} title="No alerts yet" description="Alerts arrive as the AI detects actionable signals" />
        ) : (
          <div className="space-y-2">
            {alertsQuery.data!.map(a => (
              <div key={a.id} className="bg-gray-950 border border-gray-800 rounded p-3 animate-fade-in">
                <div className="flex items-center gap-2">
                  <Badge className={cn(levelColor(a.level), 'border')}>{a.level}</Badge>
                  <span className="font-semibold text-sm">{a.symbol}</span>
                  <span className="text-sm text-gray-300 truncate">{a.title}</span>
                  <Badge className="bg-gray-800/60 text-gray-400 border-gray-700 ml-auto">{a.channel}</Badge>
                  <Badge className="bg-gray-800/60 text-gray-400 border-gray-700">{a.status}</Badge>
                  <span className="text-xs text-gray-500">{formatRelative(a.sentAt)}</span>
                </div>
                <pre className="text-xs text-gray-300 whitespace-pre-wrap mt-2">{a.body}</pre>
              </div>
            ))}
          </div>
        )}
      </Card>
    </div>
  );
}
