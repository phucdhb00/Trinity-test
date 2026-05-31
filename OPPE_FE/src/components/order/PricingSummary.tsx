import { useOrderStore } from '../../stores/orderStore';
import { Calculator, CheckCircle2, AlertCircle, Loader2 } from 'lucide-react';

export function PricingSummary() {
  const { result, loading, error, items, checkout, checkoutLoading, checkoutResult, checkoutError, resetOrder } = useOrderStore();

  if (checkoutResult) {
    return (
      <div className="bg-white rounded-xl shadow-sm border border-emerald-100 p-8 flex flex-col items-center justify-center text-center h-full min-h-[300px]">
        <CheckCircle2 className="w-16 h-16 text-emerald-500 mb-4" />
        <h3 className="text-2xl font-bold text-slate-800 mb-2">Order Confirmed!</h3>
        <p className="text-slate-500 mb-2">Your order has been successfully placed.</p>
        <div className="bg-slate-50 px-4 py-2 rounded font-mono text-sm border border-slate-200 mb-6">
          Order ID: {checkoutResult.id}
        </div>
        <button
          onClick={resetOrder}
          className="px-6 py-2.5 bg-indigo-600 text-white font-medium rounded-lg hover:bg-indigo-700 transition"
        >
          Create New Order
        </button>
      </div>
    );
  }

  if (loading) {
    return (
      <div className="bg-white rounded-xl shadow-sm border border-slate-200 p-8 flex flex-col items-center justify-center h-full min-h-[300px]">
        <div className="animate-pulse flex flex-col items-center">
          <div className="w-16 h-16 bg-indigo-100 rounded-full flex items-center justify-center mb-4">
            <Calculator className="w-8 h-8 text-indigo-500 animate-bounce" />
          </div>
          <div className="h-4 bg-slate-200 rounded w-48 mb-2"></div>
          <div className="h-3 bg-slate-100 rounded w-32"></div>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="bg-red-50 rounded-xl border border-red-200 p-6 flex items-start">
        <AlertCircle className="w-6 h-6 text-red-600 mr-3 shrink-0 mt-0.5" />
        <div>
          <h3 className="text-red-800 font-semibold mb-1">Calculation Failed</h3>
          <p className="text-red-600 text-sm">{error}</p>
        </div>
      </div>
    );
  }

  if (!result) {
    return (
      <div className="bg-slate-50 border border-slate-200 border-dashed rounded-xl p-8 flex flex-col items-center justify-center text-center h-full min-h-[300px]">
        <Calculator className="w-12 h-12 text-slate-300 mb-4" />
        <h3 className="text-slate-600 font-medium font-lg">No Results Yet</h3>
        <p className="text-slate-400 text-sm mt-1 max-w-xs">
          Add items to your order and calculate pricing to view the breakdown.
        </p>
      </div>
    );
  }

  return (
    <div className="bg-white rounded-xl shadow-sm border border-indigo-100 overflow-hidden relative flex flex-col h-full min-h-[300px]">
      <div className="absolute top-0 left-0 w-full h-1 bg-indigo-500"></div>
      
      <div className="px-6 py-5 border-b border-slate-100 flex items-center bg-indigo-50/30">
        <CheckCircle2 className="w-5 h-5 text-indigo-600 mr-2" />
        <h3 className="font-semibold text-slate-800 text-lg">Pricing Result</h3>
      </div>
      
      <div className="p-6 space-y-6 flex-1">
        <div className="flex justify-between items-end pb-4 border-b border-slate-100">
          <div className="text-slate-500">Subtotal</div>
          <div className="text-xl font-medium text-slate-800">${result.subtotal.toFixed(2)}</div>
        </div>
        
        {result.appliedDiscounts.length > 0 && (
          <div className="space-y-3">
            <h4 className="text-sm font-semibold text-slate-900 uppercase tracking-wider mb-3">Applied Promotions</h4>
            {result.appliedDiscounts.map((discount, idx) => (
              <div key={idx} className="flex justify-between items-center bg-green-50/50 p-2.5 rounded-lg border border-green-100">
                <div className="text-sm text-green-800 font-medium">{discount.description}</div>
                <div className="text-sm font-bold text-green-600">
                  {discount.amount < 0 ? "-" : "+"}${Math.abs(discount.amount).toFixed(2)}
                </div>
              </div>
            ))}
            
            <div className="flex justify-between items-end pt-3 pb-2">
              <div className="text-slate-500 font-medium">Total Savings</div>
              <div className="text-green-600 font-bold">-${result.discount.toFixed(2)}</div>
            </div>
          </div>
        )}

        <div className="bg-slate-900 text-white rounded-xl p-6 mt-6 shadow-md relative overflow-hidden">
          <div className="absolute -right-4 -bottom-4 opacity-10">
            <Calculator className="w-24 h-24" />
          </div>
          <div className="relative z-10 flex justify-between items-end">
            <div>
              <div className="text-slate-400 text-sm mb-1 uppercase tracking-wider font-semibold">Final Price</div>
              <div className="text-4xl font-extrabold tracking-tight">
                <span className="text-indigo-400 mr-1">$</span>
                {result.finalPrice.toFixed(2)}
              </div>
            </div>
          </div>
        </div>

        <div className="mt-8 pt-4 border-t border-slate-100">
          {checkoutError && (
            <div className="mb-4 text-sm text-red-600 bg-red-50 p-3 border border-red-200 rounded-lg flex items-start">
              <AlertCircle className="w-5 h-5 mr-2 shrink-0" />
              {checkoutError}
            </div>
          )}

          <button
            disabled={checkoutLoading || items.length === 0}
            onClick={() => checkout()}
            className="w-full py-4 bg-emerald-600 hover:bg-emerald-700 text-white rounded-lg font-semibold text-lg shadow-sm flex justify-center items-center disabled:opacity-50 transition-colors"
          >
            {checkoutLoading ? (
              <Loader2 className="w-6 h-6 animate-spin mr-2"/>
            ) : (
              <CheckCircle2 className="w-6 h-6 mr-2" />
            )}
            {checkoutLoading ? "Processing..." : "Confirm & Place Order"}
          </button>
        </div>
      </div>
    </div>
  );
}
