import { useEffect, useRef, useState } from 'react';

export function useSse<T>(channel: 'candles' | 'opinions' | 'alerts', eventName: string): T | null {
  const [data, setData] = useState<T | null>(null);
  const ref = useRef<EventSource | null>(null);

  useEffect(() => {
    const url = `/api/stream/${channel}`;
    const es = new EventSource(url, { withCredentials: false });
    ref.current = es;
    es.addEventListener(eventName, (ev: MessageEvent) => {
      try {
        setData(JSON.parse(ev.data));
      } catch {
        // ignore
      }
    });
    es.onerror = () => {
      // EventSource auto-reconnects
    };
    return () => {
      es.close();
      ref.current = null;
    };
  }, [channel, eventName]);

  return data;
}
