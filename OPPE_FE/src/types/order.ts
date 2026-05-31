export interface OrderItem {
  sku: string;
  quantity: number;
}

export interface OrderCalculateRequest {
  customerType: "NORMAL" | "VIP";
  couponCode?: string;
  items: OrderItem[];
}

export interface AppliedDiscount {
  description: string;
  amount: number;
}

export interface OrderCalculateResponse {
  subtotal: number;
  discount: number;
  finalPrice: number;
  appliedDiscounts: AppliedDiscount[];
}

export interface OrderDto {
  id: number;
  customerType: "NORMAL" | "VIP";
  couponCode?: string;
  subtotal: number;
  discount: number;
  finalPrice: number;
  createdAt: string;
}
