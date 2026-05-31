import { create } from 'zustand';
import type { OrderItem, OrderCalculateResponse, OrderDto } from '../types/order';
import { api } from '../services/HttpPricingApi';

interface OrderState {
  items: OrderItem[];
  customerType: "NORMAL" | "VIP";
  couponCode: string;
  result: OrderCalculateResponse | null;
  loading: boolean;
  error: string | null;
  
  checkoutLoading: boolean;
  checkoutResult: OrderDto | null;
  checkoutError: string | null;

  // Actions
  addItem: (item: OrderItem) => void;
  removeItem: (sku: string) => void;
  updateQuantity: (sku: string, quantity: number) => void;
  setCustomerType: (type: "NORMAL" | "VIP") => void;
  setCouponCode: (code: string) => void;
  resetOrder: () => void;
  calculatePricing: () => Promise<void>;
  checkout: () => Promise<void>;
}

export const useOrderStore = create<OrderState>((set, get) => ({
  items: [],
  customerType: "NORMAL",
  couponCode: "",
  result: null,
  loading: false,
  error: null,
  checkoutLoading: false,
  checkoutResult: null,
  checkoutError: null,

  addItem: (item) => set((state) => {
    const existing = state.items.find(i => i.sku === item.sku);
    if (existing) {
      return {
        items: state.items.map(i => i.sku === item.sku ? { ...i, quantity: i.quantity + item.quantity } : i)
      };
    }
    return { items: [...state.items, item] };
  }),

  removeItem: (sku) => set((state) => ({
    items: state.items.filter(i => i.sku !== sku)
  })),

  updateQuantity: (sku, quantity) => set((state) => ({
    items: state.items.map(i => i.sku === sku ? { ...i, quantity } : i)
  })),

  setCustomerType: (customerType) => set({ customerType }),

  setCouponCode: (couponCode) => set({ couponCode }),

  resetOrder: () => set({
    items: [],
    customerType: "NORMAL",
    couponCode: "",
    result: null,
    error: null,
    checkoutLoading: false,
    checkoutResult: null,
    checkoutError: null
  }),

  calculatePricing: async () => {
    const state = get();
    if (state.items.length === 0) {
      set({ error: "Order must contain at least one item." });
      return;
    }
    
    set({ loading: true, error: null, result: null, checkoutError: null, checkoutResult: null });
    
    try {
      const response = await api.calculateOrder({
        customerType: state.customerType,
        couponCode: state.couponCode,
        items: state.items
      });
      set({ result: response, loading: false });
    } catch (err: any) {
      set({ error: err.message || "Failed to calculate pricing.", loading: false });
    }
  },

  checkout: async () => {
    const state = get();
    if (state.items.length === 0) return;
    set({ checkoutLoading: true, checkoutError: null });
    try {
      const response = await api.checkout({
        customerType: state.customerType,
        couponCode: state.couponCode,
        items: state.items
      });
      set({ checkoutResult: response, checkoutLoading: false });
    } catch (err: any) {
      set({ checkoutError: err.message || "Failed to checkout.", checkoutLoading: false });
    }
  }
}));
