import { create } from 'zustand';

interface AppState {
  selectedSymbol: string;
  selectedTimeframe: string;
  prices: Record<string, number>;
  setSymbol: (s: string) => void;
  setTimeframe: (t: string) => void;
  setPrices: (p: Record<string, number>) => void;
}

export const useAppStore = create<AppState>((set) => ({
  selectedSymbol: 'BTCUSDT',
  selectedTimeframe: '15m',
  prices: {},
  setSymbol: (s) => set({ selectedSymbol: s }),
  setTimeframe: (t) => set({ selectedTimeframe: t }),
  setPrices: (p) => set({ prices: p }),
}));
