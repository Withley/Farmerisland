'use client';

import { useEffect } from 'react';
import Image from 'next/image';
import { useTranslations, useLocale } from 'next-intl';
import { Link } from '@/i18n/routing';
import { Button } from '@/components/ui/button';
import { Card, CardContent } from '@/components/ui/card';
import { api, type ApiResponse } from '@/lib/api';
import type { CartItem } from '@/types';
import { useCartStore } from '@/store/cart-store';
import { useAuthStore } from '@/store/auth-store';
import { formatPrice, getLocalizedField } from '@/lib/utils';

export default function CartPage() {
  const t = useTranslations('cart');
  const locale = useLocale();
  const token = useAuthStore((s) => s.token);
  const { items, setItems } = useCartStore();

  useEffect(() => {
    if (token) {
      api.get<ApiResponse<CartItem[]>>('/cart').then((r) => setItems(r.data.data));
    }
  }, [token, setItems]);

  const subtotal = items.reduce(
    (sum, i) => sum + Number(i.product.price) * i.quantity,
    0
  );
  const shipping = subtotal >= 50 ? 0 : 3;
  const total = subtotal + shipping;

  if (!token) {
    return (
      <div className="mx-auto max-w-lg p-12 text-center">
        <p>Please <Link href="/login" className="text-eco-600">login</Link> to view your cart.</p>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-4xl px-4 py-10">
      <h1 className="font-display text-3xl font-bold">{t('title')}</h1>
      {items.length === 0 ? (
        <p className="mt-8 text-muted-foreground">{t('empty')}</p>
      ) : (
        <>
          <div className="mt-8 space-y-4">
            {items.map((item) => (
              <Card key={item.id}>
                <CardContent className="flex gap-4 p-4">
                  {item.product.primaryImageUrl && (
                    <div className="relative h-20 w-20 shrink-0 overflow-hidden rounded-xl">
                      <Image src={item.product.primaryImageUrl} alt="" fill className="object-cover" />
                    </div>
                  )}
                  <div className="flex-1">
                    <p className="font-medium">{getLocalizedField(item.product, 'name', locale)}</p>
                    <p className="text-sm text-muted-foreground">Qty: {item.quantity}</p>
                  </div>
                  <p className="font-semibold">
                    {formatPrice(Number(item.product.price) * item.quantity, item.product.currency)}
                  </p>
                </CardContent>
              </Card>
            ))}
          </div>
          <div className="mt-8 rounded-2xl border bg-card p-6">
            <div className="flex justify-between"><span>{t('subtotal')}</span><span>{formatPrice(subtotal)}</span></div>
            <div className="flex justify-between"><span>{t('shipping')}</span><span>{formatPrice(shipping)}</span></div>
            <div className="mt-2 flex justify-between text-lg font-bold"><span>{t('total')}</span><span>{formatPrice(total)}</span></div>
            <Link href="/checkout"><Button className="mt-6 w-full" size="lg">{t('checkout')}</Button></Link>
          </div>
        </>
      )}
    </div>
  );
}
