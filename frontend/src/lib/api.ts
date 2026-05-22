import axios from 'axios';
import type {
  AlertLog, Candle, ExchangeFlow, FearGreed, MempoolState, NewsItem, Opinion,
  PortfolioSnapshot, Position, StablecoinFlow, TrackedWallet, WhaleTransaction,
} from './types';

const auth = btoa('ghassen:changeme');

export const api = axios.create({
  baseURL: '/api',
  headers: { Authorization: `Basic ${auth}` },
});

export const Api = {
  candles: (symbol: string, timeframe = '15m', limit = 200) =>
    api.get<Candle[]>('/candles', { params: { symbol, timeframe, limit } }).then(r => r.data),
  symbols: () => api.get<string[]>('/symbols').then(r => r.data),
  prices: () => api.get<Record<string, number>>('/prices').then(r => r.data),

  positions: (status: 'open' | 'closed' | 'all' = 'open', symbol?: string) =>
    api.get<Position[]>('/positions', { params: { status, symbol } }).then(r => r.data),
  openPosition: (data: {
    symbol: string; side: 'long' | 'short';
    entryPrice: number; quantity: number;
    stopLoss?: number; takeProfit?: number; notes?: string;
  }) => api.post<Position>('/positions', { ...data, createdVia: 'WEB' }).then(r => r.data),
  closePosition: (id: number, exitPrice: number) =>
    api.post<Position>(`/positions/${id}/close`, { exitPrice }).then(r => r.data),
  setStop: (id: number, price: number) =>
    api.post<Position>(`/positions/${id}/stop`, { price }).then(r => r.data),
  setTarget: (id: number, price: number) =>
    api.post<Position>(`/positions/${id}/target`, { price }).then(r => r.data),
  updatePosition: (id: number, data: { stopLoss?: number; takeProfit?: number; notes?: string }) =>
    api.patch<Position>(`/positions/${id}`, data).then(r => r.data),
  portfolio: () => api.get<PortfolioSnapshot>('/portfolio/snapshot').then(r => r.data),

  opinions: (symbol?: string, limit = 20) =>
    api.get<Opinion[]>('/opinions', { params: { symbol, limit } }).then(r => r.data),
  runOpinion: (symbol: string) =>
    api.post<Opinion>('/opinions/run', null, { params: { symbol } }).then(r => r.data),

  alerts: (params?: { level?: string; symbol?: string; limit?: number }) =>
    api.get<AlertLog[]>('/alerts', { params }).then(r => r.data),

  news: (limit = 50, hours = 48) =>
    api.get<NewsItem[]>('/news', { params: { limit, hours } }).then(r => r.data),
  fearGreed: () => api.get<FearGreed>('/fear-greed').then(r => r.data),

  onchain: {
    watchlist: () => api.get<TrackedWallet[]>('/onchain/watchlist').then(r => r.data),
    flows: (symbol: string, hours = 24) =>
      api.get<ExchangeFlow>('/onchain/flows', { params: { symbol, hours } }).then(r => r.data),
    whales: (hours = 24, minUsd = 5_000_000) =>
      api.get<WhaleTransaction[]>('/onchain/whales', { params: { hours, minUsd } }).then(r => r.data),
    stablecoin: (hours = 24) =>
      api.get<StablecoinFlow>('/onchain/stablecoin', { params: { hours } }).then(r => r.data),
    mempool: () => api.get<MempoolState>('/onchain/mempool').then(r => r.data),
  },
};
