import type { OrderCalculateRequest, OrderCalculateResponse, OrderDto } from "./order";

export interface PricingApi {
  calculateOrder(request: OrderCalculateRequest): Promise<OrderCalculateResponse>;
  checkout(request: OrderCalculateRequest): Promise<OrderDto>;
}
