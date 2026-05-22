'use client';

import Image from 'next/image';
import { motion } from 'framer-motion';
import { Leaf, ShoppingCart } from 'lucide-react';
import { useLocale, useTranslations } from 'next-intl';
import { Link } from '@/i18n/routing';
import { Button } from '@/components/ui/button';
import { Card, CardContent } from '@/components/ui/card';
import { EcoScoreBadge } from '@/components/eco-score-badge';
import { formatPrice, getLocalizedField } from '@/lib/utils';
import type { ProductSummary } from '@/types';
import { api, type ApiResponse } from '@/lib/api';
import { useCartStore } from '@/store/cart-store';
import { toast } from '@/components/ui/use-toast';
import { useAuthStore } from '@/store/auth-store';

interface ProductCardProps {
  product: ProductSummary;
}

export function ProductCard({ product }: ProductCardProps) {
  const t = useTranslations('marketplace');
  const locale = useLocale();
  const token = useAuthStore((s) => s.token);
  const setItems = useCartStore((s) => s.setItems);
  const name = getLocalizedField(product, 'name', locale);

  const addToCart = async () => {
    if (!token) {
      toast({ title: 'Please login to add items', variant: 'destructive' });
      return;
    }
    try {
      const res = await api.post<ApiResponse<import('@/types').CartItem[]>>('/cart', {
        productId: product.id,
        quantity: 1,
      });
      setItems(res.data.data);
      toast({ title: 'Added to cart' });
    } catch {
      toast({ title: 'Failed to add to cart', variant: 'destructive' });
    }
  };

  return (
    <motion.div
      initial={{ opacity: 0, y: 16 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.35 }}
    >
      <Card className="group overflow-hidden transition-shadow hover:shadow-card">
        <Link href={`/marketplace/${product.slug}`}>
          <div className="relative aspect-[4/3] overflow-hidden bg-muted">
            {product.primaryImageUrl ? (
              <Image
                src={product.primaryImageUrl}
                alt={name}
                fill
                className="object-cover transition-transform duration-500 group-hover:scale-105"
                sizes="(max-width:768px) 100vw, 33vw"
              />
            ) : (
              <div className="flex h-full items-center justify-center">
                <Leaf className="h-12 w-12 text-eco-300" />
              </div>
            )}
            <div className="absolute right-3 top-3">
              <EcoScoreBadge score={Number(product.ecoScore)} size="sm" />
            </div>
          </div>
        </Link>
        <CardContent className="space-y-3 p-5">
          <Link href={`/marketplace/${product.slug}`}>
            <h3 className="font-semibold leading-tight hover:text-eco-600">{name}</h3>
          </Link>
          <p className="text-sm text-muted-foreground">{product.farmerName}</p>
          <div className="flex items-center justify-between">
            <span className="text-lg font-bold text-eco-700 dark:text-eco-400">
              {formatPrice(Number(product.price), product.currency)}
            </span>
            <Button size="sm" onClick={addToCart}>
              <ShoppingCart className="h-4 w-4" />
              {t('addToCart')}
            </Button>
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}
