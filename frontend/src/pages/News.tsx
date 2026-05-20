import { useQuery } from '@tanstack/react-query';
import { Api } from '../lib/api';
import { Card } from '../components/ui/Card';
import { Badge } from '../components/ui/Badge';
import { EmptyState } from '../components/ui/EmptyState';
import { Spinner } from '../components/ui/Spinner';
import { formatRelative, sentimentColor, cn } from '../lib/utils';
import { Newspaper, ExternalLink } from 'lucide-react';

export function News() {
  const fearGreed = useQuery({ queryKey: ['feargreed'], queryFn: Api.fearGreed, refetchInterval: 5 * 60_000 });
  const news = useQuery({
    queryKey: ['news'],
    queryFn: () => Api.news(80, 48),
    refetchInterval: 5 * 60_000,
  });

  return (
    <div className="p-4 space-y-4">
      <Card title="Fear & Greed Index">
        {fearGreed.isLoading ? <Spinner /> : (
          <div className="flex items-center gap-6">
            <div className="text-5xl font-bold text-warning">
              {fearGreed.data?.value ?? '–'}
            </div>
            <div>
              <div className="text-sm text-gray-300">{fearGreed.data?.label ?? 'No data'}</div>
              <div className="text-xs text-gray-500">{formatRelative(fearGreed.data?.fetchedAt ?? null)}</div>
            </div>
            <div className="ml-auto flex gap-2">
              {(fearGreed.data?.history ?? []).slice(0, 7).map((h, i) => (
                <div key={i} className="text-center">
                  <div className="text-xs text-gray-500">{new Date(h.at).getUTCDate()}</div>
                  <div className="text-sm font-mono">{h.value}</div>
                </div>
              ))}
            </div>
          </div>
        )}
      </Card>

      <Card title="Latest news">
        {news.isLoading ? (
          <div className="flex justify-center py-8"><Spinner /></div>
        ) : (news.data?.length ?? 0) === 0 ? (
          <EmptyState icon={<Newspaper size={32} />} title="No news fetched yet" />
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            {news.data!.map((n) => (
              <a key={n.id} href={n.url} target="_blank" rel="noreferrer"
                 className="bg-gray-950 border border-gray-800 rounded-lg p-3 hover:border-gray-600 transition group">
                <div className="flex items-center gap-2 text-xs mb-2">
                  <Badge className="bg-gray-800 text-gray-300 border-gray-700">{n.source}</Badge>
                  {n.sentiment && (
                    <Badge className={cn(sentimentColor(n.sentiment), 'border-transparent')}>{n.sentiment}</Badge>
                  )}
                  <span className="ml-auto text-gray-500">{formatRelative(n.publishedAt)}</span>
                </div>
                <div className="font-medium text-sm group-hover:text-brand line-clamp-2 flex items-start gap-2">
                  <span>{n.title}</span>
                  <ExternalLink size={12} className="opacity-50 mt-1 shrink-0" />
                </div>
                {n.summary && (
                  <div className="text-xs text-gray-400 mt-2 line-clamp-3">{n.summary}</div>
                )}
                {n.keywords?.length > 0 && (
                  <div className="flex flex-wrap gap-1 mt-2">
                    {n.keywords.map((k, i) => (
                      <span key={i} className="text-xs text-gray-500 bg-gray-900 px-1.5 py-0.5 rounded">{k}</span>
                    ))}
                  </div>
                )}
              </a>
            ))}
          </div>
        )}
      </Card>
    </div>
  );
}
