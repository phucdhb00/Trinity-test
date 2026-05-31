import axios from 'axios';
import type { PricingApi } from '../types/api';
import type { OrderCalculateRequest, OrderCalculateResponse, OrderDto } from '../types/order';
import type { Promotion, Coupon } from '../types/promotion';

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api'
});

export class HttpPricingApi implements PricingApi {
  async checkout(request: OrderCalculateRequest): Promise<OrderDto> {
    const { data } = await apiClient.post<OrderDto>('/orders', request);
    return data;
  }

  async calculateOrder(request: OrderCalculateRequest): Promise<OrderCalculateResponse> {
    const { data } = await apiClient.post<OrderCalculateResponse>('/orders/calculate', request);
    return data;
  }

  async getPromotions(): Promise<Promotion[]> {
    const { data } = await apiClient.get<any[]>('/promotions');
    return data.map((p) => ({
      id: String(p.id),
      type: p.type,
      description: p.description,
      isActive: p.active,
      config: p.config
    }));
  }

  async getCoupons(): Promise<Coupon[]> {
    const { data } = await apiClient.get<any[]>('/coupons');
    return data.map((c) => ({
      code: c.code,
      discountValue: c.discountAmount,
      description: `$${c.discountAmount} discount`,
      isActive: c.active
    }));
  }
}

export const api = new HttpPricingApi();
