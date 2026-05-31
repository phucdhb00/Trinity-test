import { useEffect, useState } from 'react';
import type { Coupon } from '../../types/promotion';
import { Ticket, CheckCircle2, XCircle, Loader2, AlertCircle } from 'lucide-react';
import { api } from '../../services/HttpPricingApi';

export function CouponTable() {
  const [coupons, setCoupons] = useState<Coupon[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api.getCoupons()
      .then(setCoupons)
      .catch(err => setError(err.message || 'Failed to load coupons'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return (
      <div className="bg-white rounded-xl shadow-sm border border-slate-200 p-8 flex flex-col items-center justify-center">
        <Loader2 className="w-8 h-8 text-indigo-500 animate-spin mb-4" />
        <p className="text-slate-500">Loading coupons...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="bg-red-50 rounded-xl border border-red-200 p-6 flex flex-col items-center justify-center text-center">
        <AlertCircle className="w-8 h-8 text-red-500 mb-2" />
        <h3 className="text-red-800 font-semibold mb-1">Failed to load</h3>
        <p className="text-red-600 text-sm">{error}</p>
      </div>
    );
  }

  return (
    <div className="bg-white rounded-xl shadow-sm border border-slate-200 overflow-hidden">
      <div className="bg-slate-50 px-6 py-4 border-b border-slate-200 flex items-center">
        <Ticket className="w-5 h-5 text-indigo-600 mr-2" />
        <h3 className="font-semibold text-slate-800">Available Coupons</h3>
      </div>
      
      <div className="overflow-x-auto">
        <table className="w-full text-left text-sm text-slate-600">
          <thead className="text-xs text-slate-500 uppercase bg-slate-50 border-b border-slate-200">
            <tr>
              <th className="px-6 py-3">Code</th>
              <th className="px-6 py-3">Value</th>
              <th className="px-6 py-3">Description</th>
              <th className="px-6 py-3">Status</th>
            </tr>
          </thead>
          <tbody>
            {coupons.length === 0 ? (
               <tr>
                 <td colSpan={4} className="px-6 py-8 text-center text-slate-500 bg-slate-50 border-b border-slate-100">
                   No coupons have been configured yet.
                 </td>
               </tr>
             ) : (
               coupons.map((coupon) => (
              <tr key={coupon.code} className="border-b border-slate-100 last:border-0 hover:bg-slate-50/50">
                <td className="px-6 py-4">
                  <span className="font-mono bg-indigo-50 text-indigo-700 px-2.5 py-1 rounded-md border border-indigo-100 font-bold">
                    {coupon.code}
                  </span>
                </td>
                <td className="px-6 py-4 font-medium text-slate-900">
                  ${coupon.discountValue}
                </td>
                <td className="px-6 py-4">
                  {coupon.description}
                </td>
                <td className="px-6 py-4">
                  {coupon.isActive ? (
                    <span className="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                      <CheckCircle2 className="w-3 h-3 mr-1" />
                      Active
                    </span>
                  ) : (
                    <span className="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium bg-slate-100 text-slate-800">
                      <XCircle className="w-3 h-3 mr-1" />
                      Inactive
                    </span>
                  )}
                </td>
              </tr>
            )))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
