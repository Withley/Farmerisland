import type { Metadata } from 'next';
import { Geist, Fraunces } from 'next/font/google';
import './globals.css';

const geistSans = Geist({ subsets: ['latin'], variable: '--font-geist-sans' });
const fraunces = Fraunces({ subsets: ['latin'], variable: '--font-display' });

export const metadata: Metadata = {
  title: 'Farmerİsland | EcoTrace',
  description: 'Eco-conscious marketplace connecting consumers with verified ecological farmers.',
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en" suppressHydrationWarning>
      <body className={`${geistSans.variable} ${fraunces.variable} font-sans min-h-screen flex flex-col`}>
        {children}
      </body>
    </html>
  );
}
