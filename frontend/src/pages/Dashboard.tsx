import { useEffect } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Api } from '../lib/api';
import { useAppStore } from '../store/useAppStore';
import { CandleChart } from '../components/charts/CandleChart';
import { Card } from '../components/ui/Card';
import { OpinionCard } from '../components/opinions/OpinionCard';
import { Spinner } from '../components/ui/Spinner';
import { EmptyState } from '../components/ui/EmptyState';
import { Badge } from '../components/ui/Badge';
import { formatPct, formatPrice, formatRelative, levelColor, pnlColor, sideColor } from '../lib/utils';
import { useSse } from '../hooks/useSse';
import type { Candle, Opinion } from '../lib/types';

export function Dashboard() {
  const { selectedSymbol, selectedTimeframe } = useAppStore();
  const qc = useQueryClient();

  const candlesQuery = useQuery({
    queryKey: ['candles', selectedSymbol, selectedTimeframe],
    queryFn: () => Api.candles(selectedSymbol, selectedTimeframe, 250),
    refetchInterval: 30_000,
  });
  const opinionsQuery = useQuery({
    queryKey: ['opinions', selectedSymbol],
    queryFn: () => Api.opinions(selectedSymbol, 5),
    refetchInterval: 60_000,
  });
  const positionsQuery = useQuery({
    queryKey: ['positions', 'open', selectedSymbol],
    queryFn: () => Api.positions('open', selectedSymbol),
    refetchInterval: 10_000,
  });
  const alertsQuery = useQuery({
    queryKey: ['alerts', selectedSymbol, 5],
    queryFn: () => Api.alerts({ symbol: selectedSymbol, limit: 5 }),
    refetchInterval: 30_000,
  });

  const btcFlowQuery = useQuery({
    queryKey: ['onchain-flows', 'BTCUSDT'],
    queryFn: () => Api.onchain.flows('BTCUSDT', 1),
    refetchInterval: 120_000,
  });

  const liveCandle = useSse<Candle>('candles', 'candle');
  const liveOpinion = useSse<Opinion>('opinions', 'opinion');

  useEffect(() => {
    if (liveCandle && liveCandle.symbol === selectedSymbol) {
      qc.invalidateQueries({ queryKey: ['candles', selectedSymbol] });
    }
  }, [liveCandle, selectedSymbol, qc]);

  useEffect(() => {
    if (liveOpinion && liveOpinion.symbol === selectedSymbol) {
      qc.invalidateQueries({ queryKey: ['opinions'] });
      qc.invalidateQueries({ queryKey: ['alerts'] });
    }
  }, [liveOpinion, selectedSymbol, qc]);

  const lastOpinion = opinionsQuery.data?.[0];
  const positions = positionsQuery.data ?? [];

  return (
    <div className="p-4 space-y-4">
      <div className="grid grid-cols-1 xl:grid-cols-3 gap-4">
        <Card title={`${selectedSymbol} · ${selectedTimeframe}`} className="xl:col-span-2" bodyClassName="p-0">
          {candlesQuery.isLoading
            ? <div className="flex items-center justify-center h-[480px]"><Spinner size={28} /></div>
            : <CandleChart candles={candlesQuery.data ?? []} />}
        </Card>

        <div className="space-y-4">
          <Card title="Last AI opinion">
            {lastOpinion ? <OpinionCard opinion={lastOpinion} /> : (
              <EmptyState title="No opinion yet" description="Waiting for first AI cycle" />
            )}
          </Card>

          <Card title={`Open positions on ${selectedSymbol}`}>
            {positions.length === 0 ? (
              <EmptyState title="No open positions" />
            ) : (
              <div className="space-y-2">
                {positions.map(p => (
                  <div key={p.id} className="bg-gray-950 border border-gray-800 rounded p-3 text-sm">
                    <div className="flex items-center justify-between">
                      <div>
                        <span className="font-semibold">#{p.id}</span>{' '}
                        <span className={sideColor(p.side)}>{p.side}</span>{' '}
                        <span className="text-gray-400">{formatPrice(p.quantity, 6)} @ {formatPrice(p.entryPrice)}</span>
                      </div>
                      <div className={pnlColor(p.unrealizedPnlPct)}>{formatPct(p.unrealizedPnlPct)}</div>
                    </div>
                    <div className="text-xs text-gray-500 mt-1">
                      stop {p.stopLoss ?? '–'} · tp {p.takeProfit ?? '–'} · opened {formatRelative(p.entryAt)}
                    </div>
                  </div>
                ))}
              </div>
            )}
          </Card>
        </div>
      </div>

      <Card title="On-chain Pulse (1h)">
        {btcFlowQuery.data ? (
          <div className="space-y-1 text-sm">
            <div className="flex justify-between">
              <span className="text-gray-400">BTC Exchange Netflow</span>
              <span className={btcFlowQuery.data.netflowUsd > 0 ? 'text-red-400' : 'text-green-400'}>
                {btcFlowQuery.data.netflowUsd > 0 ? '+' : ''}{(btcFlowQuery.data.netflowUsd / 1e6).toFixed(1)}M USD
              </span>
            </div>
            <p className="text-xs text-gray-500">
              {btcFlowQuery.data.netflowUsd > 0 ? '▲ Net inflow (bearish pressure)' : '▼ Net outflow (bullish signal)'}
            </p>
          </div>
        ) : <Spinner size={16} />}
      </Card>

      <Card title={`Recent alerts on ${selectedSymbol}`}>
        {(alertsQuery.data?.length ?? 0) === 0 ? (
          <EmptyState title="No recent alerts" />
        ) : (
          <div className="space-y-2">
            {alertsQuery.data!.map(a => (
              <div key={a.id} className="bg-gray-950 border border-gray-800 rounded p-3">
                <div className="flex items-center gap-2 mb-1">
                  <Badge className={`${levelColor(a.level)} border`}>{a.level}</Badge>
                  <span className="text-sm font-medium">{a.title}</span>
                  <span className="ml-auto text-xs text-gray-500">{formatRelative(a.sentAt)}</span>
                </div>
                <div className="text-xs text-gray-300 whitespace-pre-wrap line-clamp-3">{a.body}</div>
              </div>
            ))}
          </div>
        )}
      </Card>
    </div>
  );
}
