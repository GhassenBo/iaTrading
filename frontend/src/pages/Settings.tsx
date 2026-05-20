import { useQuery } from '@tanstack/react-query';
import { Api } from '../lib/api';
import { Card } from '../components/ui/Card';
import { Badge } from '../components/ui/Badge';

export function Settings() {
  const symbols = useQuery({ queryKey: ['symbols'], queryFn: Api.symbols });
  const prices = useQuery({ queryKey: ['prices'], queryFn: Api.prices, refetchInterval: 5_000 });

  return (
    <div className="p-4 space-y-4">
      <Card title="Configured symbols">
        <div className="flex flex-wrap gap-2">
          {(symbols.data ?? []).map(s => (
            <Badge key={s} className="bg-gray-800 text-gray-200 border-gray-700">
              {s} <span className="ml-2 text-brand">{prices.data?.[s] ?? '–'}</span>
            </Badge>
          ))}
        </div>
        <p className="text-xs text-gray-500 mt-3">
          Edit SYMBOLS in <code>.env</code> and restart the backend container to change.
        </p>
      </Card>

      <Card title="Cycle intervals">
        <div className="grid grid-cols-2 gap-4 text-sm">
          <div>
            <div className="label">Agent cycle</div>
            <div>Every <span className="font-mono">AGENT_INTERVAL_MINUTES</span> min (default 15)</div>
          </div>
          <div>
            <div className="label">Detector cycle</div>
            <div>Every <span className="font-mono">DETECTOR_INTERVAL_SECONDS</span> s (default 90)</div>
          </div>
        </div>
      </Card>

      <Card title="LLM models">
        <div className="text-sm space-y-1">
          <div>Agent: <code className="text-brand">claude-sonnet-4-6</code></div>
          <div>Light: <code className="text-brand">claude-haiku-4-5-20251001</code></div>
        </div>
        <p className="text-xs text-gray-500 mt-3">Edit ANTHROPIC_MODEL_AGENT / ANTHROPIC_MODEL_LIGHT in .env.</p>
      </Card>

      <Card title="Telegram">
        <p className="text-sm text-gray-400">
          The bot replies only to the chat ID set in <code>TELEGRAM_ALLOWED_CHAT_ID</code>.
          Send <code>/start</code> to the bot to test the connection.
        </p>
      </Card>

      <Card title="Authentication">
        <p className="text-sm text-gray-400">
          Web UI uses Basic Auth (set <code>APP_USERNAME</code> / <code>APP_PASSWORD</code>).
          The Vite dev server injects credentials automatically for development.
        </p>
      </Card>
    </div>
  );
}
