'use client';

import { useEffect, useState } from 'react';
import { useTranslations, useLocale } from 'next-intl';
import { Search } from 'lucide-react';
import { Input } from '@/components/ui/input';
import { ProductCard } from '@/components/product-card';
import { Skeleton } from '@/components/ui/skeleton';
import { api, type ApiResponse, type PageResponse } from '@/lib/api';
import type { Category, ProductSummary } from '@/types';

export default function MarketplacePage() {
  const t = useTranslations('marketplace');
  const locale = useLocale();
  const [products, setProducts] = useState<ProductSummary[]>([]);
  const [categories, setCategories] = useState<Category[]>([]);
  const [search, setSearch] = useState('');
  const [categoryId, setCategoryId] = useState<number | undefined>();
  const [minEco, setMinEco] = useState<number | undefined>();
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get<ApiResponse<Category[]>>('/categories').then((r) => setCategories(r.data.data));
  }, []);

  useEffect(() => {
    setLoading(true);
    api
      .get<ApiResponse<PageResponse<ProductSummary>>>('/products', {
        params: { search: search || undefined, categoryId, minEco, size: 24 },
      })
      .then((r) => setProducts(r.data.data.content))
      .finally(() => setLoading(false));
  }, [search, categoryId, minEco]);

  const catName = (c: Category) =>
    locale === 'az' ? c.nameAz || c.nameEn : locale === 'ru' ? c.nameRu || c.nameEn : c.nameEn;

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
      <h1 className="font-display text-3xl font-bold">{t('title')}</h1>

      <div className="mt-8 flex flex-col gap-4 lg:flex-row">
        <div className="relative flex-1">
          <Search className="absolute left-4 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            className="pl-11"
            placeholder={t('search')}
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
        </div>
        <select
          className="h-11 rounded-2xl border border-border bg-card px-4"
          value={categoryId ?? ''}
          onChange={(e) => setCategoryId(e.target.value ? Number(e.target.value) : undefined)}
        >
          <option value="">All categories</option>
          {categories.map((c) => (
            <option key={c.id} value={c.id}>{catName(c)}</option>
          ))}
        </select>
        <select
          className="h-11 rounded-2xl border border-border bg-card px-4"
          value={minEco ?? ''}
          onChange={(e) => setMinEco(e.target.value ? Number(e.target.value) : undefined)}
        >
          <option value="">Min {t('ecoScore')}</option>
          <option value="90">90+</option>
          <option value="85">85+</option>
          <option value="80">80+</option>
        </select>
      </div>

      <div className="mt-10 grid gap-6 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
        {loading
          ? Array.from({ length: 8 }).map((_, i) => <Skeleton key={i} className="aspect-[4/3]" />)
          : products.length === 0
            ? <p className="col-span-full text-center text-muted-foreground">{t('noResults')}</p>
            : products.map((p) => <ProductCard key={p.id} product={p} />)}
      </div>
    </div>
  );
}
