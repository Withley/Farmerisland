'use client';

import * as React from 'react';

type ToastMessage = { title: string; description?: string; variant?: 'default' | 'destructive' };

const listeners: Array<(t: ToastMessage) => void> = [];

export function toast(message: ToastMessage) {
  listeners.forEach((l) => l(message));
}

export function useToast() {
  const [messages, setMessages] = React.useState<ToastMessage[]>([]);

  React.useEffect(() => {
    const listener = (t: ToastMessage) => {
      setMessages((prev) => [...prev, t]);
      setTimeout(() => setMessages((prev) => prev.slice(1)), 4000);
    };
    listeners.push(listener);
    return () => {
      const idx = listeners.indexOf(listener);
      if (idx > -1) listeners.splice(idx, 1);
    };
  }, []);

  return { messages, toast };
}
