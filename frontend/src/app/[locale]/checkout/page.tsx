'use client';

import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useTranslations } from 'next-intl';
import { useRouter } from '@/i18n/routing';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { api, type ApiResponse } from '@/lib/api';
import type { Order } from '@/types';
import { useAuthStore } from '@/store/auth-store';
import { useCartStore } from '@/store/cart-store';
import { toast } from '@/components/ui/use-toast';

const schema = z.object({
  shippingAddress: z.string().min(5),
  notes: z.string().optional(),
});

type FormData = z.infer<typeof schema>;

export default function CheckoutPage() {
  const t = useTranslations('checkout');
  const router = useRouter();
  const token = useAuthStore((s) => s.token);
  const setItems = useCartStore((s) => s.setItems);
  const { register, handleSubmit, formState: { isSubmitting } } = useForm<FormData>({
    resolver: zodResolver(schema),
  });

  const onSubmit = async (data: FormData) => {
    try {
      await api.post<ApiResponse<Order>>('/orders/checkout', data);
      setItems([]);
      toast({ title: t('success') });
      router.push('/orders');
    } catch {
      toast({ title: 'Checkout failed', variant: 'destructive' });
    }
  };

  if (!token) {
    router.push('/login');
    return null;
  }

  return (
    <div className="mx-auto max-w-lg px-4 py-10">
      <Card>
        <CardHeader><CardTitle>{t('title')} (Demo Payment)</CardTitle></CardHeader>
        <CardContent>
          <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
            <div>
              <Label>{t('address')}</Label>
              <Input {...register('shippingAddress')} placeholder="Bakı, Nizami küç. 45" />
            </div>
            <div>
              <Label>{t('notes')}</Label>
              <Input {...register('notes')} />
            </div>
            <p className="text-sm text-muted-foreground">
              This is a demo checkout — no real payment is processed.
            </p>
            <Button type="submit" className="w-full" disabled={isSubmitting}>{t('placeOrder')}</Button>
          </form>
        </CardContent>
      </Card>
    </div>
  );
}
