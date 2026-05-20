import { useQuery } from '@tanstack/react-query';
import { Api } from '../../lib/api';
import { useAppStore } from '../../store/useAppStore';
import { Select } from '../ui/Select';
import { formatPrice } from '../../lib/utils';

export function Header() {
  const { selectedSymbol, setSymbol, selectedTimeframe, setTimeframe } = useAppStore();
  const { data: symbols = ['BTCUSDT'] } = useQuery({
    queryKey: ['symbols'],
    queryFn: Api.symbols,
    staleTime: 60_000,
  });
  const { data: prices = {} } = useQuery({
    queryKey: ['prices'],
    queryFn: Api.prices,
    refetchInterval: 5000,
  });

  return (
    <header className="h-14 px-4 flex items-center gap-4 border-b border-gray-800 bg-gray-950/60 backdrop-blur sticky top-0 z-10">
      <Select
        value={selectedSymbol}
        options={symbols}
        onChange={setSymbol}
        className="w-32"
      />
      <Select
        value={selectedTimeframe}
        options={['15m', '1h', '4h', '1d']}
        onChange={setTimeframe}
        className="w-20"
      />
      <div className="ml-auto flex items-center gap-6">
        {Object.entries(prices).map(([s, p]) => (
          <div key={s} className="text-xs">
            <span className="text-gray-500">{s}: </span>
            <span className="font-semibold text-gray-100">${formatPrice(p)}</span>
          </div>
        ))}
      </div>
    </header>
  );
}
