'use client';

import { useEffect, useState } from 'react';
import { Link } from '@/i18n/routing';
import { useLocale } from 'next-intl';
import { useAuthStore } from '@/store/auth-store';
import { api, type ApiResponse, type PageResponse } from '@/lib/api';
import type { ProductSummary } from '@/types';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { getLocalizedField } from '@/lib/utils';
import { toast } from '@/components/ui/use-toast';

export default function FarmerDashboardPage() {
  const { hasRole, token } = useAuthStore();
  const locale = useLocale();
  const [products, setProducts] = useState<ProductSummary[]>([]);
  const [form, setForm] = useState({
    nameEn: '', price: '', stockQuantity: '', ecoScore: '85', primaryImageUrl: '',
  });

  const load = () => {
    api.get<ApiResponse<PageResponse<ProductSummary>>>('/farmer/products').then((r) => setProducts(r.data.data.content));
  };

  useEffect(() => {
    if (token && hasRole('ROLE_FARMER')) load();
  }, [token, hasRole]);

  const create = async () => {
    await api.post('/farmer/products', {
      nameEn: form.nameEn,
      price: Number(form.price),
      stockQuantity: Number(form.stockQuantity),
      ecoScore: Number(form.ecoScore),
      primaryImageUrl: form.primaryImageUrl || undefined,
      descriptionEn: 'Fresh eco product from our farm.',
    });
    toast({ title: 'Product created (pending approval)' });
    load();
  };

  if (!hasRole('ROLE_FARMER')) {
    return <p className="p-12 text-center">Farmer access required.</p>;
  }

  return (
    <div className="mx-auto max-w-7xl px-4 py-10">
      <h1 className="font-display text-3xl font-bold">Farmer Dashboard</h1>
      <div className="mt-8 grid gap-8 lg:grid-cols-2">
        <Card>
          <CardHeader><CardTitle>Add Product</CardTitle></CardHeader>
          <CardContent className="space-y-4">
            <div><Label>Name (EN)</Label><Input value={form.nameEn} onChange={(e) => setForm({ ...form, nameEn: e.target.value })} /></div>
            <div><Label>Price</Label><Input type="number" value={form.price} onChange={(e) => setForm({ ...form, price: e.target.value })} /></div>
            <div><Label>Stock</Label><Input type="number" value={form.stockQuantity} onChange={(e) => setForm({ ...form, stockQuantity: e.target.value })} /></div>
            <div><Label>Image URL</Label><Input value={form.primaryImageUrl} onChange={(e) => setForm({ ...form, primaryImageUrl: e.target.value })} /></div>
            <Button onClick={create}>Create Product</Button>
          </CardContent>
        </Card>
        <div>
          <h2 className="mb-4 text-xl font-semibold">Your Products</h2>
          <Link href="/farmer/orders" className="mb-4 inline-block text-eco-600 hover:underline">View Orders →</Link>
          <div className="space-y-3">
            {products.map((p) => (
              <Card key={p.id} className="p-4">
                <p className="font-medium">{getLocalizedField(p, 'name', locale)}</p>
                <p className="text-sm text-muted-foreground">Stock: {p.stockQuantity} · Eco: {p.ecoScore}</p>
              </Card>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
