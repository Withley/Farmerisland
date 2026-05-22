'use client';

import { useEffect } from 'react';
import { useTranslations } from 'next-intl';
import { Link, useRouter } from '@/i18n/routing';
import { useAuthStore } from '@/store/auth-store';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Package, MessageCircle, ShoppingBag, User } from 'lucide-react';

export default function DashboardPage() {
  const t = useTranslations('dashboard');
  const { user, token, hasRole } = useAuthStore();
  const router = useRouter();

  useEffect(() => {
    if (!token) router.push('/login');
  }, [token, router]);

  if (!user) return null;

  const links = [
    { href: '/orders', icon: Package, label: 'Orders' },
    { href: '/cart', icon: ShoppingBag, label: 'Cart' },
    { href: '/chat', icon: MessageCircle, label: 'Chat' },
    { href: '/profile', icon: User, label: 'Profile' },
  ];

  return (
    <div className="mx-auto max-w-7xl px-4 py-10">
      <h1 className="font-display text-3xl font-bold">
        {t('welcome')}, {user.firstName}
      </h1>
      <p className="mt-2 text-muted-foreground">
        {hasRole('ROLE_ADMIN') ? t('admin') : hasRole('ROLE_FARMER') ? t('farmer') : t('consumer')}
      </p>
      <div className="mt-10 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
        {links.map((l) => (
          <Link key={l.href} href={l.href}>
            <Card className="transition-shadow hover:shadow-card">
              <CardHeader>
                <l.icon className="h-8 w-8 text-eco-600" />
                <CardTitle>{l.label}</CardTitle>
              </CardHeader>
              <CardContent><p className="text-sm text-muted-foreground">Manage your {l.label.toLowerCase()}</p></CardContent>
            </Card>
          </Link>
        ))}
      </div>
    </div>
  );
}
