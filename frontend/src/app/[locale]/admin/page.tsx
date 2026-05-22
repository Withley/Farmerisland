'use client';

import { useEffect, useState } from 'react';
import { api, type ApiResponse, type PageResponse } from '@/lib/api';
import type { AdminAnalytics, ProductSummary, User } from '@/types';
import { useAuthStore } from '@/store/auth-store';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';

export default function AdminDashboardPage() {
  const { hasRole, token } = useAuthStore();
  const [analytics, setAnalytics] = useState<AdminAnalytics | null>(null);
  const [users, setUsers] = useState<User[]>([]);
  const [products, setProducts] = useState<ProductSummary[]>([]);

  useEffect(() => {
    if (token && hasRole('ROLE_ADMIN')) {
      api.get<ApiResponse<AdminAnalytics>>('/admin/analytics').then((r) => setAnalytics(r.data.data));
      api.get<ApiResponse<PageResponse<User>>>('/admin/users', { params: { size: 20 } }).then((r) => setUsers(r.data.data.content));
      api.get<ApiResponse<ProductSummary[]>>('/admin/products').then((r) => setProducts(r.data.data));
    }
  }, [token, hasRole]);

  const approve = async (id: number) => {
    await api.patch(`/admin/products/${id}/approve`);
    setProducts((prev) => prev.map((p) => (p.id === id ? { ...p, approved: true } : p)));
  };

  if (!hasRole('ROLE_ADMIN')) {
    return <p className="p-12 text-center">Admin access required.</p>;
  }

  const stats = analytics
    ? [
        { label: 'Users', value: analytics.totalUsers },
        { label: 'Farmers', value: analytics.totalFarmers },
        { label: 'Products', value: analytics.totalProducts },
        { label: 'Pending Approvals', value: analytics.pendingProductApprovals },
        { label: 'Orders', value: analytics.totalOrders },
        { label: 'Active Chats', value: analytics.activeChats },
      ]
    : [];

  return (
    <div className="mx-auto max-w-7xl px-4 py-10">
      <h1 className="font-display text-3xl font-bold">Admin Dashboard</h1>
      <div className="mt-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {stats.map((s) => (
          <Card key={s.label}>
            <CardHeader><CardTitle className="text-sm text-muted-foreground">{s.label}</CardTitle></CardHeader>
            <CardContent><p className="text-3xl font-bold">{s.value}</p></CardContent>
          </Card>
        ))}
      </div>
      <h2 className="mt-12 text-xl font-semibold">Product Moderation</h2>
      <div className="mt-4 space-y-2">
        {products.filter((p) => !p.featured).map((p) => (
          <div key={p.id} className="flex items-center justify-between rounded-2xl border p-4">
            <span>{p.nameEn}</span>
            <Button size="sm" onClick={() => approve(p.id)}>Approve</Button>
          </div>
        ))}
      </div>
      <h2 className="mt-12 text-xl font-semibold">Users</h2>
      <div className="mt-4 space-y-2">
        {users.map((u) => (
          <div key={u.id} className="flex items-center justify-between rounded-2xl border p-4 text-sm">
            <span>{u.email} — {u.firstName} {u.lastName}</span>
            <span className="text-muted-foreground">{u.roles?.join(', ')}</span>
          </div>
        ))}
      </div>
    </div>
  );
}
