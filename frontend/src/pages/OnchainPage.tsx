import { useQuery } from '@tanstack/react-query';
import { Api } from '../lib/api';
import { Card } from '../components/ui/Card';
import { Badge } from '../components/ui/Badge';
import { EmptyState } from '../components/ui/EmptyState';
import { Spinner } from '../components/ui/Spinner';
import { formatRelative, formatShort } from '../lib/utils';

function fmtUsd(n: number): string {
  const abs = Math.abs(n);
  if (abs >= 1e9) return `$${(n / 1e9).toFixed(2)}B`;
  if (abs >= 1e6) return `$${(n / 1e6).toFixed(1)}M`;
  if (abs >= 1e3) return `$${(n / 1e3).toFixed(0)}K`;
  return `$${n.toFixed(0)}`;
}

function fmtMillion(n: number): string {
  return `$${(n / 1e6).toFixed(1)}M`;
}

function netflowColor(net: number): string {
  return net > 0 ? 'text-red-400' : 'text-green-400';
}

function netflowBadge(net: number): string {
  return net > 0
    ? 'text-red-400 bg-red-400/10 border-red-400/30'
    : 'text-green-400 bg-green-400/10 border-green-400/30';
}

function categoryBadge(category: string): string {
  switch (category) {
    case 'exchange_in': return 'text-red-400 bg-red-400/10 border-red-400/30';
    case 'exchange_out': return 'text-green-400 bg-green-400/10 border-green-400/30';
    case 'stablecoin_treasury_out': return 'text-yellow-400 bg-yellow-400/10 border-yellow-400/30';
    default: return 'text-gray-400 bg-gray-700/20 border-gray-600';
  }
}

function mempoolColor(count: number): string {
  if (count > 200_000) return 'text-red-400';
  if (count > 100_000) return 'text-yellow-400';
  return 'text-green-400';
}

function shortAddress(addr: string): string {
  return `${addr.slice(0, 8)}...${addr.slice(-6)}`;
}

function FlowCard({ symbol, label }: { symbol: string; label: string }) {
  const query = useQuery({
    queryKey: ['onchain-flows', symbol],
    queryFn: () => Api.onchain.flows(symbol, 24),
    refetchInterval: 60_000,
  });

  return (
    <Card title={`${label} Netflow 24h`}>
      {query.isLoading ? (
        <div className="flex justify-center py-4"><Spinner size={20} /></div>
      ) : query.error ? (
        <EmptyState title="Data unavailable" description="Backend endpoint not yet available" />
      ) : query.data ? (
        <div className="space-y-3">
          <div className="flex items-center gap-3">
            <Badge className={netflowBadge(query.data.netflowUsd)}>
              {query.data.netflowUsd > 0 ? 'Net Inflow' : 'Net Outflow'}
            </Badge>
            <span className={`text-lg font-bold ${netflowColor(query.data.netflowUsd)}`}>
              {fmtUsd(query.data.netflowUsd)}
            </span>
          </div>
          <div className="grid grid-cols-2 gap-2 text-sm">
            <div>
              <div className="text-gray-500 text-xs">Inflow</div>
              <div className="text-red-400">{fmtUsd(query.data.inflowUsd)}</div>
            </div>
            <div>
              <div className="text-gray-500 text-xs">Outflow</div>
              <div className="text-green-400">{fmtUsd(query.data.outflowUsd)}</div>
            </div>
          </div>
          {query.data.byExchange.length > 0 && (
            <div className="border-t border-gray-800 pt-2">
              <div className="text-xs text-gray-500 mb-1">By Exchange</div>
              <div className="space-y-1">
                {query.data.byExchange.slice(0, 5).map((ex) => (
                  <div key={ex.name} className="flex justify-between text-xs">
                    <span className="text-gray-400">{ex.name}</span>
                    <span className={netflowColor(ex.netflowUsd)}>{fmtUsd(ex.netflowUsd)}</span>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      ) : null}
    </Card>
  );
}

export function Onchain() {
  const whalesQuery = useQuery({
    queryKey: ['onchain-whales'],
    queryFn: () => Api.onchain.whales(24, 5_000_000),
    refetchInterval: 60_000,
  });

  const stablecoinQuery = useQuery({
    queryKey: ['onchain-stablecoin'],
    queryFn: () => Api.onchain.stablecoin(24),
    refetchInterval: 60_000,
  });

  const mempoolQuery = useQuery({
    queryKey: ['onchain-mempool'],
    queryFn: () => Api.onchain.mempool(),
    refetchInterval: 60_000,
  });

  const watchlistQuery = useQuery({
    queryKey: ['onchain-watchlist'],
    queryFn: () => Api.onchain.watchlist(),
    refetchInterval: 60_000,
  });

  const activeCount = watchlistQuery.data?.filter((w) => w.active).length ?? 0;

  return (
    <div className="p-4 space-y-4">
      {/* Section 1 — Exchange Netflow */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <FlowCard symbol="BTCUSDT" label="BTC" />
        <FlowCard symbol="ETHUSDT" label="ETH" />
      </div>

      {/* Section 2 — Whale Movements */}
      <Card title="Whale Movements (24h)">
        {whalesQuery.isLoading ? (
          <div className="flex justify-center py-6"><Spinner size={20} /></div>
        ) : whalesQuery.error ? (
          <EmptyState title="Data unavailable" description="Backend endpoint not yet available" />
        ) : (whalesQuery.data?.length ?? 0) === 0 ? (
          <EmptyState title="No significant whale activity detected" />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="text-xs text-gray-500 border-b border-gray-800">
                  <th className="text-left pb-2 pr-4">Time</th>
                  <th className="text-left pb-2 pr-4">Label</th>
                  <th className="text-left pb-2 pr-4">Category</th>
                  <th className="text-right pb-2 pr-4">Amount USD</th>
                  <th className="text-left pb-2">From → To</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-800/50">
                {whalesQuery.data!.map((tx) => (
                  <tr key={tx.id} className="text-xs">
                    <td className="py-2 pr-4 text-gray-500 whitespace-nowrap">{formatShort(tx.observedAt)}</td>
                    <td className="py-2 pr-4 text-gray-300 font-mono whitespace-nowrap">{tx.symbol}</td>
                    <td className="py-2 pr-4">
                      <Badge className={categoryBadge(tx.category)}>{tx.category}</Badge>
                    </td>
                    <td className="py-2 pr-4 text-right font-medium text-gray-200 whitespace-nowrap">
                      {fmtMillion(tx.amountUsd)}
                    </td>
                    <td className="py-2 text-gray-400 whitespace-nowrap">
                      {tx.fromLabel ?? '?'} → {tx.toLabel ?? '?'}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>

      {/* Section 3 + 4 — Stablecoin & Mempool side-by-side */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <Card title="Stablecoin Supply Change (24h)">
          {stablecoinQuery.isLoading ? (
            <div className="flex justify-center py-4"><Spinner size={20} /></div>
          ) : stablecoinQuery.error ? (
            <EmptyState title="Data unavailable" description="Backend endpoint not yet available" />
          ) : stablecoinQuery.data ? (
            <div className="space-y-3">
              <div className="flex justify-between items-center">
                <span className="text-gray-400 text-sm">USDT Supply</span>
                <span className={stablecoinQuery.data.usdtSupplyChange >= 0 ? 'text-green-400 font-medium' : 'text-red-400 font-medium'}>
                  {stablecoinQuery.data.usdtSupplyChange >= 0 ? '▲ ' : '▼ '}
                  {fmtUsd(Math.abs(stablecoinQuery.data.usdtSupplyChange))}
                </span>
              </div>
              <div className="flex justify-between items-center">
                <span className="text-gray-400 text-sm">USDC Supply</span>
                <span className={stablecoinQuery.data.usdcSupplyChange >= 0 ? 'text-green-400 font-medium' : 'text-red-400 font-medium'}>
                  {stablecoinQuery.data.usdcSupplyChange >= 0 ? '▲ ' : '▼ '}
                  {fmtUsd(Math.abs(stablecoinQuery.data.usdcSupplyChange))}
                </span>
              </div>
              <div className="border-t border-gray-800 pt-2 flex justify-between items-center">
                <span className="text-gray-300 text-sm font-medium">Total Change</span>
                <span className={stablecoinQuery.data.totalChange >= 0 ? 'text-green-400 font-bold' : 'text-red-400 font-bold'}>
                  {stablecoinQuery.data.totalChange >= 0 ? '▲ ' : '▼ '}
                  {fmtUsd(Math.abs(stablecoinQuery.data.totalChange))}
                </span>
              </div>
              <p className="text-xs text-gray-500">
                {stablecoinQuery.data.totalChange >= 0
                  ? 'Rising stablecoin supply may signal incoming buy pressure'
                  : 'Falling stablecoin supply may signal reduced liquidity'}
              </p>
            </div>
          ) : null}
        </Card>

        <Card title="BTC Mempool">
          {mempoolQuery.isLoading ? (
            <div className="flex justify-center py-4"><Spinner size={20} /></div>
          ) : mempoolQuery.error ? (
            <EmptyState title="Data unavailable" description="Backend endpoint not yet available" />
          ) : mempoolQuery.data ? (
            <div className="space-y-3">
              <div className="flex justify-between items-center">
                <span className="text-gray-400 text-sm">Pending Transactions</span>
                <span className={`font-bold text-lg ${mempoolColor(mempoolQuery.data.pendingCount)}`}>
                  {mempoolQuery.data.pendingCount.toLocaleString()}
                </span>
              </div>
              <div className="flex justify-between items-center">
                <span className="text-gray-400 text-sm">Total Value Pending</span>
                <span className="text-gray-200 font-medium">
                  {mempoolQuery.data.pendingTotalBtc.toFixed(2)} BTC
                </span>
              </div>
              <p className="text-xs text-gray-500">
                {mempoolQuery.data.pendingCount > 200_000
                  ? 'High congestion — network fees elevated'
                  : mempoolQuery.data.pendingCount > 100_000
                  ? 'Moderate congestion'
                  : 'Network clear — low congestion'}
              </p>
            </div>
          ) : null}
        </Card>
      </div>

      {/* Section 5 — Watchlist */}
      <Card
        title="Tracked Wallets"
        action={<Badge className="text-brand bg-brand/10 border-brand/30">{activeCount} active</Badge>}
      >
        {watchlistQuery.isLoading ? (
          <div className="flex justify-center py-6"><Spinner size={20} /></div>
        ) : watchlistQuery.error ? (
          <EmptyState title="Data unavailable" description="Backend endpoint not yet available" />
        ) : (watchlistQuery.data?.length ?? 0) === 0 ? (
          <EmptyState title="No wallets tracked" description="Add wallets to the watchlist via the backend" />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="text-xs text-gray-500 border-b border-gray-800">
                  <th className="text-left pb-2 pr-4">Label</th>
                  <th className="text-left pb-2 pr-4">Entity</th>
                  <th className="text-left pb-2 pr-4">Chain</th>
                  <th className="text-left pb-2 pr-4">Category</th>
                  <th className="text-right pb-2 pr-4">Last Balance</th>
                  <th className="text-left pb-2">Last Checked</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-800/50">
                {watchlistQuery.data!.slice(0, 50).map((w) => (
                  <tr key={w.id} className="text-xs">
                    <td className="py-2 pr-4">
                      <div className="text-gray-200 font-medium">{w.label}</div>
                      <div className="text-gray-600 font-mono">{shortAddress(w.address)}</div>
                    </td>
                    <td className="py-2 pr-4 text-gray-400">{w.entity}</td>
                    <td className="py-2 pr-4 text-gray-400 uppercase">{w.chain}</td>
                    <td className="py-2 pr-4">
                      <Badge className={categoryBadge(w.category)}>{w.category}</Badge>
                    </td>
                    <td className="py-2 pr-4 text-right text-gray-300">
                      {w.lastBalance !== null ? fmtUsd(w.lastBalance) : '–'}
                    </td>
                    <td className="py-2 text-gray-500">{formatRelative(w.lastCheckedAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>
    </div>
  );
}
