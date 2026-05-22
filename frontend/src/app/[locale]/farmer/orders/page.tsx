'use client';

import { useEffect, useState } from 'react';
import { api, type ApiResponse, type PageResponse } from '@/lib/api';
import type { Order } from '@/types';
import { useAuthStore } from '@/store/auth-store';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { formatPrice } from '@/lib/utils';

export default function FarmerOrdersPage() {
  const { hasRole, token } = useAuthStore();
  const [orders, setOrders] = useState<Order[]>([]);

  useEffect(() => {
    if (token && hasRole('ROLE_FARMER')) {
      api.get<ApiResponse<PageResponse<Order>>>('/farmer/orders').then((r) => setOrders(r.data.data.content));
    }
  }, [token, hasRole]);

  return (
    <div className="mx-auto max-w-4xl px-4 py-10">
      <h1 className="font-display text-3xl font-bold">Farmer Orders</h1>
      <div className="mt-8 space-y-4">
        {orders.map((o) => (
          <Card key={o.id}>
            <CardHeader><CardTitle>{o.orderNumber}</CardTitle></CardHeader>
            <CardContent>
              <p>{o.status}</p>
              <p className="font-bold">{formatPrice(Number(o.total))}</p>
            </CardContent>
          </Card>
        ))}
      </div>
    </div>
  );
}
