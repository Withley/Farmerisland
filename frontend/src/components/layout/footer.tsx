'use client';

import { useTranslations } from 'next-intl';
import { Leaf } from 'lucide-react';

export function Footer() {
  const t = useTranslations('nav');

  return (
    <footer className="mt-auto border-t border-border bg-surface-muted/50">
      <div className="mx-auto max-w-7xl px-4 py-12 sm:px-6 lg:px-8">
        <div className="flex flex-col items-center gap-4 text-center md:flex-row md:justify-between md:text-left">
          <div className="flex items-center gap-2 text-eco-700 dark:text-eco-400">
            <Leaf className="h-6 w-6" />
            <span className="font-bold">Farmerİsland · EcoTrace</span>
          </div>
          <p className="text-sm text-muted-foreground">
            © {new Date().getFullYear()} EcoTrace. Connecting eco-conscious consumers with verified farmers.
          </p>
        </div>
      </div>
    </footer>
  );
}
