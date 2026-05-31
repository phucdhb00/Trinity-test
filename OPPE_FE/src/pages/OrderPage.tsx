import { OrderForm } from '../components/order/OrderForm';
import { PricingSummary } from '../components/order/PricingSummary';

export default function OrderPage() {
  return (
    <div className="animate-in fade-in duration-500">
      <div className="mb-8">
        <h1 className="text-3xl font-extrabold text-slate-900 tracking-tight">Order Builder</h1>
        <p className="mt-2 text-slate-500">Configure your order to compute real-time promotional pricing.</p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
        <div className="lg:col-span-7">
          <OrderForm />
        </div>
        <div className="lg:col-span-5">
          <div className="sticky top-24">
            <PricingSummary />
          </div>
        </div>
      </div>
    </div>
  );
}
