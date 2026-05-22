'use client';

import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useTranslations } from 'next-intl';
import { Link, useRouter } from '@/i18n/routing';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { api, type ApiResponse } from '@/lib/api';
import type { AuthResponse } from '@/types';
import { useAuthStore } from '@/store/auth-store';
import { toast } from '@/components/ui/use-toast';

const schema = z.object({
  email: z.string().email(),
  password: z.string().min(8),
  firstName: z.string().min(1),
  lastName: z.string().min(1),
  role: z.enum(['ROLE_CONSUMER', 'ROLE_FARMER']).default('ROLE_CONSUMER'),
  farmName: z.string().optional(),
});

type FormData = z.infer<typeof schema>;

export default function RegisterPage() {
  const t = useTranslations('auth');
  const router = useRouter();
  const setAuth = useAuthStore((s) => s.setAuth);
  const { register, handleSubmit, watch, formState: { errors, isSubmitting } } = useForm<FormData>({
    resolver: zodResolver(schema),
    defaultValues: { role: 'ROLE_CONSUMER' },
  });

  const role = watch('role');

  const onSubmit = async (data: FormData) => {
    try {
      const res = await api.post<ApiResponse<AuthResponse>>('/auth/register', data);
      setAuth(res.data.data.accessToken, res.data.data.user);
      toast({ title: 'Account created!' });
      router.push('/dashboard');
    } catch {
      toast({ title: 'Registration failed', variant: 'destructive' });
    }
  };

  return (
    <div className="mx-auto flex min-h-[70vh] max-w-md items-center px-4 py-12">
      <Card className="w-full">
        <CardHeader>
          <CardTitle className="font-display text-2xl">{t('registerTitle')}</CardTitle>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
            <div className="grid grid-cols-2 gap-4">
              <div>
                <Label>{t('firstName')}</Label>
                <Input {...register('firstName')} />
              </div>
              <div>
                <Label>{t('lastName')}</Label>
                <Input {...register('lastName')} />
              </div>
            </div>
            <div>
              <Label>{t('email')}</Label>
              <Input type="email" {...register('email')} />
            </div>
            <div>
              <Label>{t('password')}</Label>
              <Input type="password" {...register('password')} />
            </div>
            <div>
              <Label>Account type</Label>
              <select className="h-11 w-full rounded-2xl border px-4" {...register('role')}>
                <option value="ROLE_CONSUMER">Consumer</option>
                <option value="ROLE_FARMER">Farmer</option>
              </select>
            </div>
            {role === 'ROLE_FARMER' && (
              <div>
                <Label>Farm name</Label>
                <Input {...register('farmName')} />
              </div>
            )}
            <Button type="submit" className="w-full" disabled={isSubmitting}>{t('registerBtn')}</Button>
          </form>
          <p className="mt-4 text-center text-sm">
            {t('hasAccount')}{' '}
            <Link href="/login" className="text-eco-600 hover:underline">{t('loginBtn')}</Link>
          </p>
        </CardContent>
      </Card>
    </div>
  );
}
