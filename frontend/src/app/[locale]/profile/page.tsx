'use client';

import { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { useAuthStore } from '@/store/auth-store';
import { api, type ApiResponse } from '@/lib/api';
import type { User } from '@/types';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { toast } from '@/components/ui/use-toast';

export default function ProfilePage() {
  const { user, updateUser, token } = useAuthStore();
  const { register, handleSubmit, reset } = useForm({
    defaultValues: { firstName: '', lastName: '', phone: '', locale: 'en', theme: 'light' },
  });

  useEffect(() => {
    if (token) {
      api.get<ApiResponse<User>>('/users/me').then((r) => {
        updateUser(r.data.data);
        reset(r.data.data);
      });
    }
  }, [token, updateUser, reset]);

  const onSubmit = async (data: Record<string, string>) => {
    const res = await api.put<ApiResponse<User>>('/users/me', data);
    updateUser(res.data.data);
    toast({ title: 'Profile updated' });
  };

  return (
    <div className="mx-auto max-w-lg px-4 py-10">
      <Card>
        <CardHeader><CardTitle>Profile Settings</CardTitle></CardHeader>
        <CardContent>
          <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
            <div><Label>First name</Label><Input {...register('firstName')} /></div>
            <div><Label>Last name</Label><Input {...register('lastName')} /></div>
            <div><Label>Phone</Label><Input {...register('phone')} /></div>
            <div>
              <Label>Locale</Label>
              <select className="h-11 w-full rounded-2xl border px-4" {...register('locale')}>
                <option value="en">English</option>
                <option value="az">Azərbaycan</option>
                <option value="ru">Русский</option>
              </select>
            </div>
            <Button type="submit">Save</Button>
          </form>
          {user && <p className="mt-4 text-sm text-muted-foreground">{user.email}</p>}
        </CardContent>
      </Card>
    </div>
  );
}
