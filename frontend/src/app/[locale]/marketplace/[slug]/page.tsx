'use client';

import { useEffect, useState } from 'react';
import Image from 'next/image';
import { useParams } from 'next/navigation';
import { useLocale, useTranslations } from 'next-intl';
import { Link } from '@/i18n/routing';
import { api, type ApiResponse } from '@/lib/api';
import type { ProductDetail } from '@/types';
import { EcoScoreBadge } from '@/components/eco-score-badge';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Skeleton } from '@/components/ui/skeleton';
import { formatPrice, getLocalizedField } from '@/lib/utils';
import { useAuthStore } from '@/store/auth-store';
import { useCartStore } from '@/store/cart-store';
import { toast } from '@/components/ui/use-toast';

export default function ProductDetailPage() {
  const { slug } = useParams<{ slug: string }>();
  const locale = useLocale();
  const t = useTranslations('product');
  const tm = useTranslations('marketplace');
  const [product, setProduct] = useState<ProductDetail | null>(null);
  const token = useAuthStore((s) => s.token);
  const setItems = useCartStore((s) => s.setItems);

  useEffect(() => {
    if (slug) {
      api.get<ApiResponse<ProductDetail>>(`/products/${slug}`).then((r) => setProduct(r.data.data));
    }
  }, [slug]);

  if (!product) return <div className="mx-auto max-w-7xl p-8"><Skeleton className="h-96 w-full" /></div>;

  const name = getLocalizedField(product, 'name', locale);
  const desc = getLocalizedField(product, 'description', locale);

  const addToCart = async () => {
    if (!token) { toast({ title: 'Please login', variant: 'destructive' }); return; }
    const res = await api.post('/cart', { productId: product.id, quantity: 1 });
    setItems(res.data.data);
    toast({ title: 'Added to cart' });
  };

  const ecoFields = [
    { label: t('production'), value: product.productionMethod },
    { label: t('chemicals'), value: product.chemicalUsageInfo },
    { label: t('sustainability'), value: product.sustainabilityInfo },
    { label: t('packaging'), value: product.packagingType },
    { label: t('origin'), value: product.farmOrigin },
    { label: t('harvest'), value: product.harvestDate },
    { label: t('notes'), value: product.ecologyNotes },
  ];

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
      <div className="grid gap-10 lg:grid-cols-2">
        <div className="relative aspect-square overflow-hidden rounded-3xl bg-muted">
          {product.images?.[0]?.url && (
            <Image src={product.images[0].url} alt={name} fill className="object-cover" priority />
          )}
        </div>
        <div>
          <EcoScoreBadge score={Number(product.ecoScore)} size="lg" className="mb-4" />
          <h1 className="font-display text-4xl font-bold">{name}</h1>
          <Link href={`/farmers/${product.farmer.slug}`} className="mt-2 block text-eco-600 hover:underline">
            {product.farmer.farmName}
          </Link>
          <p className="mt-4 text-muted-foreground">{desc}</p>
          <p className="mt-6 text-3xl font-bold text-eco-700">{formatPrice(Number(product.price), product.currency)}</p>
          <Button size="lg" className="mt-6" onClick={addToCart}>{tm('addToCart')}</Button>
        </div>
      </div>

      <Card className="mt-12">
        <CardHeader>
          <CardTitle>{t('ecoTransparency')}</CardTitle>
        </CardHeader>
        <CardContent className="grid gap-4 sm:grid-cols-2">
          {ecoFields.filter((f) => f.value).map((f) => (
            <div key={f.label} className="rounded-2xl bg-muted/50 p-4">
              <p className="text-sm font-medium text-eco-700">{f.label}</p>
              <p className="mt-1 text-sm">{f.value}</p>
            </div>
          ))}
        </CardContent>
      </Card>
    </div>
  );
}
