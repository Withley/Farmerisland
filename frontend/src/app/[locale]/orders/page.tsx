'use client';

import { useEffect, useState } from 'react';
import { useTranslations } from 'next-intl';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { api, type ApiResponse, type PageResponse } from '@/lib/api';
import type { Order } from '@/types';
import { useAuthStore } from '@/store/auth-store';
import { formatPrice } from '@/lib/utils';
import { Link } from '@/i18n/routing';

export default function OrdersPage() {
  const t = useTranslations('nav');
  const token = useAuthStore((s) => s.token);
  const [orders, setOrders] = useState<Order[]>([]);

  useEffect(() => {
    if (token) {
      api.get<ApiResponse<PageResponse<Order>>>('/orders').then((r) => setOrders(r.data.data.content));
    }
  }, [token]);

  if (!token) {
    return <p className="p-12 text-center">Please <Link href="/login" className="text-eco-600">login</Link>.</p>;
  }

  return (
    <div className="mx-auto max-w-4xl px-4 py-10">
      <h1 className="font-display text-3xl font-bold">{t('orders')}</h1>
      <div className="mt-8 space-y-4">
        {orders.map((o) => (
          <Card key={o.id}>
            <CardHeader className="flex flex-row items-center justify-between">
              <CardTitle className="text-lg">{o.orderNumber}</CardTitle>
              <span className="rounded-full bg-eco-100 px-3 py-1 text-sm text-eco-800 dark:bg-eco-900 dark:text-eco-200">
                {o.status}
              </span>
            </CardHeader>
            <CardContent>
              <p className="font-bold">{formatPrice(Number(o.total))}</p>
              <ul className="mt-2 text-sm text-muted-foreground">
                {o.items?.map((i) => (
                  <li key={i.id}>{i.productName} × {i.quantity}</li>
                ))}
              </ul>
            </CardContent>
          </Card>
        ))}
      </div>
    </div>
  );
}
