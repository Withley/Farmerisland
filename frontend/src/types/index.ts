export interface User {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  phone?: string;
  avatarUrl?: string;
  locale: string;
  theme: string;
  roles: string[];
  farmerId?: number;
  active: boolean;
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  user: User;
}

export interface ProductSummary {
  id: number;
  slug: string;
  nameEn: string;
  nameAz?: string;
  nameRu?: string;
  price: number;
  currency: string;
  ecoScore: number;
  stockQuantity: number;
  unit: string;
  featured?: boolean;
  primaryImageUrl?: string;
  farmerId: number;
  farmerName: string;
  farmerSlug: string;
  categoryId?: number;
  categorySlug?: string;
}

export interface ProductDetail extends ProductSummary {
  descriptionEn?: string;
  descriptionAz?: string;
  descriptionRu?: string;
  productionMethod?: string;
  chemicalUsageInfo?: string;
  sustainabilityInfo?: string;
  packagingType?: string;
  farmOrigin?: string;
  harvestDate?: string;
  ecologyNotes?: string;
  farmer: Farmer;
  category?: Category;
  images: ProductImage[];
}

export interface ProductImage {
  id: number;
  url: string;
  altText?: string;
  isPrimary?: boolean;
}

export interface Farmer {
  id: number;
  userId: number;
  farmName: string;
  slug: string;
  description?: string;
  location?: string;
  region?: string;
  certified?: boolean;
  approved?: boolean;
  coverImageUrl?: string;
  ecoPractices?: string;
  sustainabilityScore?: number;
  ownerName?: string;
}

export interface Category {
  id: number;
  nameEn: string;
  nameAz?: string;
  nameRu?: string;
  slug: string;
  icon?: string;
}

export interface CartItem {
  id: number;
  quantity: number;
  product: ProductSummary;
}

export interface Order {
  id: number;
  orderNumber: string;
  status: string;
  subtotal: number;
  shippingFee: number;
  total: number;
  shippingAddress?: string;
  notes?: string;
  createdAt: string;
  items: OrderItem[];
}

export interface OrderItem {
  id: number;
  productId: number;
  productName: string;
  farmerId: number;
  farmerName: string;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
}

export interface Chat {
  id: number;
  consumerId: number;
  consumerName: string;
  farmerId: number;
  farmerName: string;
  lastMessageAt?: string;
}

export interface Message {
  id: number;
  chatId: number;
  senderId: number;
  senderName: string;
  content: string;
  readAt?: string;
  createdAt: string;
}

export interface Notification {
  id: number;
  title: string;
  message?: string;
  type: string;
  read: boolean;
  link?: string;
  createdAt: string;
}

export interface AdminAnalytics {
  totalUsers: number;
  totalFarmers: number;
  totalProducts: number;
  pendingProductApprovals: number;
  totalOrders: number;
  pendingOrders: number;
  activeChats: number;
}
