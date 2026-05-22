import { type ClassValue, clsx } from 'clsx';
import { twMerge } from 'tailwind-merge';

export function cn(...inputs: ClassValue[]) {
  return twMerge(clsx(inputs));
}

export function formatPrice(price: number, currency = 'AZN') {
  return `${price.toFixed(2)} ${currency}`;
}

export function getLocalizedField(
  obj: { nameEn?: string; nameAz?: string; nameRu?: string; descriptionEn?: string; descriptionAz?: string; descriptionRu?: string },
  field: 'name' | 'description',
  locale: string
): string {
  if (field === 'name') {
    if (locale === 'az' && obj.nameAz) return obj.nameAz;
    if (locale === 'ru' && obj.nameRu) return obj.nameRu;
    return obj.nameEn ?? '';
  }
  if (locale === 'az' && obj.descriptionAz) return obj.descriptionAz;
  if (locale === 'ru' && obj.descriptionRu) return obj.descriptionRu;
  return obj.descriptionEn ?? '';
}
