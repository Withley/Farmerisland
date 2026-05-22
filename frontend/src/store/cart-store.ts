'use client';

import { create } from 'zustand';
import type { CartItem } from '@/types';

interface CartState {
  items: CartItem[];
  setItems: (items: CartItem[]) => void;
  itemCount: () => number;
}

export const useCartStore = create<CartState>((set, get) => ({
  items: [],
  setItems: (items) => set({ items }),
  itemCount: () => get().items.reduce((sum, i) => sum + i.quantity, 0),
}));
