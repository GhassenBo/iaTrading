export interface Candle {
  symbol: string;
  timeframe: string;
  time: string;
  open: number | string;
  high: number | string;
  low: number | string;
  close: number | string;
  volume: number | string;
}

export type Side = 'LONG' | 'SHORT';
export type PositionStatus = 'OPEN' | 'CLOSED';

export interface Position {
  id: number;
  symbol: string;
  side: Side;
  entryPrice: number | string;
  quantity: number | string;
  entryAt: string;
  status: PositionStatus;
  exitPrice?: number | string | null;
  exitAt?: string | null;
  stopLoss?: number | string | null;
  takeProfit?: number | string | null;
  notes?: string | null;
  createdVia: 'TELEGRAM' | 'WEB';
  currentPrice?: number | string | null;
  unrealizedPnl?: number | string | null;
  unrealizedPnlPct?: number | string | null;
  realizedPnl?: number | string | null;
}

export interface PortfolioSnapshot {
  openPositions: Position[];
  totalUnrealizedPnl: number | string | null;
  exposureBySymbol: Record<string, number | string>;
  openCount: number;
  closedCount: number;
}

export interface PositionAdvice {
  position_id: number;
  action: 'hold' | 'reduce' | 'close' | 'add' | 'move_stop' | 'move_target';
  rationale: string;
  confidence: number;
  suggested_stop?: number | null;
  suggested_target?: number | null;
}

export interface EntryOpportunity {
  side: 'long' | 'short';
  entry_zone: number[];
  stop: number;
  targets: number[];
  risk_reward: number;
  confidence: number;
  rationale: string;
}

export type Direction = 'BULLISH' | 'BEARISH' | 'NEUTRAL';
export type Horizon = 'SCALP' | 'SWING' | 'POSITION';
export type AlertLevel = 'INFO' | 'SIGNAL' | 'ACTION';
export type OpinionTrigger = 'SCHEDULED' | 'OPPORTUNITY_DETECTOR';

export interface Opinion {
  id: number;
  symbol: string;
  createdAt: string;
  direction: Direction;
  confidence: number;
  horizon: Horizon;
  keySignals: string[];
  invalidationLevel?: number | null;
  targetZones: number[];
  riskFlags: string[];
  reasoning: string;
  positionAdvice: PositionAdvice[] | null;
  entryOpportunity?: EntryOpportunity | null;
  trigger: OpinionTrigger;
  triggerReason?: string | null;
  alertLevel: AlertLevel;
}

export interface AlertLog {
  id: number;
  opinionId?: number | null;
  level: AlertLevel;
  symbol: string;
  title: string;
  body: string;
  sentAt: string;
  channel: 'TELEGRAM' | 'DB_ONLY';
  status: 'SENT' | 'FAILED' | 'SUPPRESSED';
}

export interface NewsItem {
  id: number;
  source: string;
  title: string;
  url: string;
  publishedAt: string;
  summary?: string | null;
  sentiment?: 'BULLISH' | 'BEARISH' | 'NEUTRAL' | null;
  keywords: string[];
}

export interface FearGreedHistoryPoint {
  at: string;
  value: number;
  label: string;
}

export interface FearGreed {
  value: number | null;
  label: string | null;
  fetchedAt: string | null;
  history: FearGreedHistoryPoint[];
}

export interface TrackedWallet {
  id: number;
  address: string;
  chain: string;
  label: string;
  entity: string;
  category: string;
  lastBalance: number | null;
  lastCheckedAt: string | null;
  active: boolean;
}

export interface WhaleTransaction {
  id: number;
  txHash: string;
  chain: string;
  symbol: string;
  amountNative: number;
  amountUsd: number;
  fromLabel: string | null;
  toLabel: string | null;
  category: string;
  observedAt: string;
}

export interface ExchangeFlow {
  symbol: string;
  hours: number;
  inflowUsd: number;
  outflowUsd: number;
  netflowUsd: number;
  byExchange: { name: string; netflowUsd: number }[];
}

export interface StablecoinFlow {
  usdtSupplyChange: number;
  usdcSupplyChange: number;
  totalChange: number;
  hours: number;
}

export interface MempoolState {
  pendingCount: number;
  pendingTotalBtc: number;
}
