import type { FormEvent } from 'react';
import { useState } from 'react';
import { useOrderStore } from '../../stores/orderStore';
import { OrderItemTable } from './OrderItemTable';
import { Tags, UserCheck } from 'lucide-react';
import { api } from '../../services/HttpPricingApi';

export function OrderForm() {
  const { customerType, setCustomerType, couponCode, setCouponCode, loading, calculatePricing, items } = useOrderStore();
  const [couponStatus, setCouponStatus] = useState<'IDLE' | 'LOADING' | 'VALID' | 'INVALID'>('IDLE');
  const [couponMessage, setCouponMessage] = useState('');

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault();
    if (items.length > 0) {
      calculatePricing();
    }
  };

  const handleApplyCoupon = async () => {
    if (!couponCode.trim()) {
      setCouponStatus('INVALID');
      setCouponMessage('Please enter a coupon code.');
      return;
    }
    
    setCouponStatus('LOADING');
    try {
      const coupons = await api.getCoupons();
      const isValid = coupons.some((c) => c.code.toUpperCase() === couponCode.trim().toUpperCase() && c.isActive);
      
      if (isValid) {
        setCouponStatus('VALID');
        setCouponMessage('Coupon code is valid!');
      } else {
        setCouponStatus('INVALID');
        setCouponMessage('Invalid or inactive coupon code.');
      }
    } catch {
      setCouponStatus('INVALID');
      setCouponMessage('Failed to validate coupon.');
    }
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-6">
      <OrderItemTable />

      <div className="bg-white rounded-xl shadow-sm border border-slate-200 overflow-hidden">
        <div className="bg-slate-50 px-6 py-4 border-b border-slate-200">
          <h3 className="font-semibold text-slate-800">Order Details</h3>
        </div>
        <div className="p-6 space-y-6">
          
          <div>
            <label className="flex items-center text-sm font-medium text-slate-700 mb-2">
              <UserCheck className="w-4 h-4 mr-2" />
              Customer Type
            </label>
            <select
              className="w-full bg-white border border-slate-300 text-slate-900 rounded-lg focus:ring-indigo-500 focus:border-indigo-500 block p-2.5 outline-none transition-colors"
              value={customerType}
              onChange={(e) => setCustomerType(e.target.value as "NORMAL" | "VIP")}
            >
              <option value="NORMAL">Normal Customer</option>
              <option value="VIP">VIP Customer</option>
            </select>
          </div>

          <div>
            <label className="flex items-center text-sm font-medium text-slate-700 mb-2">
              <Tags className="w-4 h-4 mr-2" />
              Coupon Code
            </label>
            <div className="flex gap-2">
              <input
                type="text"
                placeholder="e.g. SUMMER10"
                className={`flex-1 bg-white border text-slate-900 rounded-lg focus:ring-indigo-500 focus:border-indigo-500 block p-2.5 outline-none transition-colors ${
                  couponStatus === 'VALID' ? 'border-green-500 bg-green-50' : 
                  couponStatus === 'INVALID' ? 'border-red-500 bg-red-50' : 'border-slate-300'
                }`}
                value={couponCode}
                onChange={(e) => {
                  setCouponCode(e.target.value.toUpperCase());
                  setCouponStatus('IDLE');
                  setCouponMessage('');
                }}
              />
              <button
                type="button"
                onClick={handleApplyCoupon}
                disabled={!couponCode.trim() || couponStatus === 'LOADING'}
                className="px-5 py-2.5 bg-slate-100 text-slate-700 font-medium rounded-lg hover:bg-slate-200 border border-slate-300 transition-colors disabled:opacity-50 disabled:cursor-not-allowed min-w-[100px] flex justify-center"
              >
                {couponStatus === 'LOADING' ? (
                   <svg className="animate-spin h-5 w-5 text-slate-500" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                     <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
                     <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                   </svg>
                ) : "Apply"}
              </button>
            </div>
            {couponMessage && (
              <p className={`mt-2 text-sm font-medium ${couponStatus === 'VALID' ? 'text-green-600' : 'text-red-500'}`}>
                {couponMessage}
              </p>
            )}
          </div>

        </div>
        <div className="bg-slate-50 px-6 py-4 border-t border-slate-200">
          <button
            type="submit"
            disabled={loading || items.length === 0}
            className={`w-full py-3 px-4 rounded-lg text-white font-medium shadow-sm transition-all focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 
              ${loading || items.length === 0 ? 'bg-slate-400 cursor-not-allowed' : 'bg-indigo-600 hover:bg-indigo-700 hover:shadow-md'}`}
          >
            {loading ? (
              <span className="flex items-center justify-center">
                <svg className="animate-spin -ml-1 mr-3 h-5 w-5 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                  <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
                  <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                </svg>
                Calculating Pricing...
              </span>
            ) : (
              "Calculate Pricing"
            )}
          </button>
        </div>
      </div>
    </form>
  );
}
