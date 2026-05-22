'use client';

import { motion } from 'framer-motion';
import { ArrowRight, Shield, Truck, Leaf } from 'lucide-react';
import { useTranslations } from 'next-intl';
import { Link } from '@/i18n/routing';
import { Button } from '@/components/ui/button';
import { ProductCard } from '@/components/product-card';
import { useEffect, useState } from 'react';
import { api, type ApiResponse, type PageResponse } from '@/lib/api';
import type { ProductSummary } from '@/types';
import { Skeleton } from '@/components/ui/skeleton';

export default function HomePage() {
  const t = useTranslations('hero');
  const [featured, setFeatured] = useState<ProductSummary[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api
      .get<ApiResponse<PageResponse<ProductSummary>>>('/products', {
        params: { featured: true, size: 4 },
      })
      .then((res) => setFeatured(res.data.data.content))
      .catch(() => setFeatured([]))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div>
      <section className="relative overflow-hidden bg-gradient-to-b from-eco-50 to-background px-4 py-20 dark:from-eco-950 dark:to-background sm:px-6 lg:px-8">
        <div className="mx-auto max-w-7xl">
          <motion.div
            initial={{ opacity: 0, y: 24 }}
            animate={{ opacity: 1, y: 0 }}
            className="max-w-2xl"
          >
            <p className="mb-4 text-sm font-medium uppercase tracking-widest text-eco-600">EcoTrace Platform</p>
            <h1 className="font-display text-4xl font-bold tracking-tight text-balance sm:text-5xl lg:text-6xl">
              {t('title')}
            </h1>
            <p className="mt-6 text-lg text-muted-foreground">{t('subtitle')}</p>
            <div className="mt-8 flex flex-wrap gap-4">
              <Link href="/marketplace">
                <Button size="lg">
                  {t('cta')} <ArrowRight className="ml-2 h-5 w-5" />
                </Button>
              </Link>
              <Link href="/about">
                <Button size="lg" variant="outline">{t('secondary')}</Button>
              </Link>
            </div>
          </motion.div>
        </div>
      </section>

      <section className="mx-auto max-w-7xl px-4 py-16 sm:px-6 lg:px-8">
        <div className="grid gap-6 sm:grid-cols-3">
          {[
            { icon: Shield, title: 'Verified Farmers', desc: 'Every farm is reviewed for ecological practices.' },
            { icon: Leaf, title: 'Eco Transparency', desc: 'Full production, chemical, and sustainability data.' },
            { icon: Truck, title: 'Low-Impact Delivery', desc: 'Minimized environmental harm from farm to door.' },
          ].map((item, i) => (
            <motion.div
              key={item.title}
              initial={{ opacity: 0, y: 16 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true }}
              transition={{ delay: i * 0.1 }}
              className="rounded-2xl border border-border bg-card p-6 shadow-soft"
            >
              <item.icon className="mb-4 h-8 w-8 text-eco-600" />
              <h3 className="font-semibold">{item.title}</h3>
              <p className="mt-2 text-sm text-muted-foreground">{item.desc}</p>
            </motion.div>
          ))}
        </div>
      </section>

      <section className="bg-surface-muted/30 px-4 py-16 sm:px-6 lg:px-8">
        <div className="mx-auto max-w-7xl">
          <h2 className="mb-8 font-display text-3xl font-bold">Featured Eco Products</h2>
          <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
            {loading
              ? Array.from({ length: 4 }).map((_, i) => <Skeleton key={i} className="aspect-[4/3] w-full" />)
              : featured.map((p) => <ProductCard key={p.id} product={p} />)}
          </div>
        </div>
      </section>
    </div>
  );
}
