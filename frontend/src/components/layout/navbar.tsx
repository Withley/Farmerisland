'use client';

import { useTranslations, useLocale } from 'next-intl';
import { Link, usePathname, useRouter } from '@/i18n/routing';
import { Leaf, ShoppingCart, MessageCircle, User, Menu, X } from 'lucide-react';
import { useState } from 'react';
import { Button } from '@/components/ui/button';
import { useAuthStore } from '@/store/auth-store';
import { useCartStore } from '@/store/cart-store';
import { ThemeToggle } from '@/components/theme-toggle';
import { LanguageSwitcher } from '@/components/language-switcher';
import { cn } from '@/lib/utils';

export function Navbar() {
  const t = useTranslations('nav');
  const locale = useLocale();
  const pathname = usePathname();
  const router = useRouter();
  const { user, token, logout, hasRole } = useAuthStore();
  const cartCount = useCartStore((s) => s.itemCount());
  const [open, setOpen] = useState(false);

  const links = [
    { href: '/', label: t('home') },
    { href: '/marketplace', label: t('marketplace') },
    { href: '/about', label: t('about') },
    { href: '/contact', label: t('contact') },
  ];

  const handleLogout = () => {
    logout();
    router.push('/login');
  };

  return (
    <header className="sticky top-0 z-50 border-b border-border/60 bg-background/80 backdrop-blur-xl">
      <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
        <Link href="/" className="flex items-center gap-2 font-display text-xl font-bold text-eco-700 dark:text-eco-400">
          <Leaf className="h-7 w-7" />
          <span>Farmerİsland</span>
        </Link>

        <nav className="hidden items-center gap-6 md:flex">
          {links.map((l) => (
            <Link
              key={l.href}
              href={l.href}
              className={cn(
                'text-sm font-medium transition-colors hover:text-eco-600',
                pathname === l.href && 'text-eco-600'
              )}
            >
              {l.label}
            </Link>
          ))}
        </nav>

        <div className="flex items-center gap-2">
          <LanguageSwitcher />
          <ThemeToggle />
          {token && (
            <>
              <Link href="/cart" className="relative rounded-2xl p-2 hover:bg-accent">
                <ShoppingCart className="h-5 w-5" />
                {cartCount > 0 && (
                  <span className="absolute -right-1 -top-1 flex h-5 w-5 items-center justify-center rounded-full bg-eco-600 text-[10px] text-white">
                    {cartCount}
                  </span>
                )}
              </Link>
              <Link href="/chat" className="rounded-2xl p-2 hover:bg-accent">
                <MessageCircle className="h-5 w-5" />
              </Link>
            </>
          )}
          {token ? (
            <div className="hidden items-center gap-2 md:flex">
              <Link href="/dashboard">
                <Button variant="ghost" size="sm">
                  <User className="mr-1 h-4 w-4" />
                  {user?.firstName}
                </Button>
              </Link>
              {hasRole('ROLE_ADMIN') && (
                <Link href="/admin"><Button variant="outline" size="sm">{t('admin')}</Button></Link>
              )}
              {hasRole('ROLE_FARMER') && (
                <Link href="/farmer"><Button variant="outline" size="sm">{t('farmer')}</Button></Link>
              )}
              <Button variant="ghost" size="sm" onClick={handleLogout}>{t('logout')}</Button>
            </div>
          ) : (
            <div className="hidden gap-2 md:flex">
              <Link href="/login"><Button variant="ghost" size="sm">{t('login')}</Button></Link>
              <Link href="/register"><Button size="sm">{t('register')}</Button></Link>
            </div>
          )}
          <button className="rounded-2xl p-2 md:hidden" onClick={() => setOpen(!open)}>
            {open ? <X /> : <Menu />}
          </button>
        </div>
      </div>

      {open && (
        <div className="border-t border-border px-4 py-4 md:hidden">
          {links.map((l) => (
            <Link key={l.href} href={l.href} className="block py-2" onClick={() => setOpen(false)}>
              {l.label}
            </Link>
          ))}
          {token ? (
            <>
              <Link href="/dashboard" className="block py-2" onClick={() => setOpen(false)}>{t('dashboard')}</Link>
              <button className="py-2 text-left" onClick={handleLogout}>{t('logout')}</button>
            </>
          ) : (
            <>
              <Link href="/login" className="block py-2">{t('login')}</Link>
              <Link href="/register" className="block py-2">{t('register')}</Link>
            </>
          )}
        </div>
      )}
    </header>
  );
}
