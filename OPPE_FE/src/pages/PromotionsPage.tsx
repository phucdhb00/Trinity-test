import { PromotionTable } from '../components/promotion/PromotionTable';
import { CouponTable } from '../components/promotion/CouponTable';

export default function PromotionsPage() {
  return (
    <div className="animate-in fade-in duration-500 space-y-8">
      <div>
        <h1 className="text-3xl font-extrabold text-slate-900 tracking-tight">Promotions & Coupons</h1>
        <p className="mt-2 text-slate-500">View currently active promotion rules and available discount coupons.</p>
      </div>

      <div className="space-y-8 max-w-4xl">
        <PromotionTable />
        <CouponTable />
      </div>
    </div>
  );
}
