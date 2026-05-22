'use client';

import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { User } from '@/types';

interface AuthState {
  token: string | null;
  user: User | null;
  setAuth: (token: string, user: User) => void;
  logout: () => void;
  updateUser: (user: User) => void;
  hasRole: (role: string) => boolean;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set, get) => ({
      token: null,
      user: null,
      setAuth: (token, user) => {
        if (typeof window !== 'undefined') {
          localStorage.setItem('fi_token', token);
          localStorage.setItem('fi_user', JSON.stringify(user));
        }
        set({ token, user });
      },
      logout: () => {
        if (typeof window !== 'undefined') {
          localStorage.removeItem('fi_token');
          localStorage.removeItem('fi_user');
        }
        set({ token: null, user: null });
      },
      updateUser: (user) => set({ user }),
      hasRole: (role) => get().user?.roles?.includes(role) ?? false,
    }),
    { name: 'fi-auth' }
  )
);
