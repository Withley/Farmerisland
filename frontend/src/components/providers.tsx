'use client';

import { ThemeProvider } from 'next-themes';
import { ToastProvider, ToastViewport } from '@/components/ui/toast';
import { useToast } from '@/components/ui/use-toast';

function Toaster() {
  const { messages } = useToast();
  return (
    <>
      {messages.map((m, i) => (
        <div key={i} className="rounded-2xl border bg-card p-4 shadow-card">
          <p className="font-medium">{m.title}</p>
          {m.description && <p className="text-sm text-muted-foreground">{m.description}</p>}
        </div>
      ))}
    </>
  );
}

export function Providers({ children }: { children: React.ReactNode }) {
  return (
    <ThemeProvider attribute="class" defaultTheme="light" enableSystem>
      <ToastProvider>
        {children}
        <Toaster />
        <ToastViewport />
      </ToastProvider>
    </ThemeProvider>
  );
}
