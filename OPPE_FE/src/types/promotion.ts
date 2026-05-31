export interface Promotion {
  id: string;
  type: string;
  description: string;
  isActive: boolean;
  config?: any;
}

export interface Coupon {
  code: string;
  discountValue?: number;
  description: string;
  isActive: boolean;
}
