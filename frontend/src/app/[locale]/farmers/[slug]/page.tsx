'use client';

import { useEffect, useState } from 'react';
import { useParams } from 'next/navigation';
import { api, type ApiResponse, type PageResponse } from '@/lib/api';
import type { Farmer, ProductSummary } from '@/types';
import { ProductCard } from '@/components/product-card';
import { EcoScoreBadge } from '@/components/eco-score-badge';

export default function FarmerProfilePage() {
  const { slug } = useParams<{ slug: string }>();
  const [farmer, setFarmer] = useState<Farmer | null>(null);
  const [products, setProducts] = useState<ProductSummary[]>([]);

  useEffect(() => {
    if (slug) {
      api.get<ApiResponse<Farmer>>(`/farmers/${slug}`).then((r) => setFarmer(r.data.data));
      api.get<ApiResponse<PageResponse<ProductSummary>>>('/products', { params: { search: '', size: 24 } })
        .then((r) => {
          const all = r.data.data.content;
          setProducts(all.filter((p) => p.farmerSlug === slug));
        });
    }
  }, [slug]);

  if (!farmer) return <div className="p-12">Loading...</div>;

  return (
    <div className="mx-auto max-w-7xl px-4 py-10">
      <div className="flex items-start gap-6">
        {farmer.sustainabilityScore != null && (
          <EcoScoreBadge score={Number(farmer.sustainabilityScore)} size="lg" />
        )}
        <div>
          <h1 className="font-display text-4xl font-bold">{farmer.farmName}</h1>
          <p className="text-muted-foreground">{farmer.location}</p>
          <p className="mt-4 max-w-2xl">{farmer.description}</p>
          {farmer.ecoPractices && (
            <p className="mt-4 rounded-2xl bg-eco-50 p-4 text-sm dark:bg-eco-950">{farmer.ecoPractices}</p>
          )}
        </div>
      </div>
      <h2 className="mt-12 text-2xl font-semibold">Products</h2>
      <div className="mt-6 grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
        {products.map((p) => <ProductCard key={p.id} product={p} />)}
      </div>
    </div>
  );
}
