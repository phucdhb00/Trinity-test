import { useState } from 'react';
import { useOrderStore } from '../../stores/orderStore';
import { Trash2, Plus } from 'lucide-react';

export function OrderItemTable() {
  const { items, addItem, removeItem, updateQuantity } = useOrderStore();
  const [sku, setSku] = useState("");
  const [quantity, setQuantity] = useState(1);
  const [errorMsg, setErrorMsg] = useState("");

  const handleAdd = (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMsg("");

    if (!sku.trim()) {
      setErrorMsg("SKU is required.");
      return;
    }

    if (quantity <= 0) {
      setErrorMsg("Quantity must be a positive number.");
      return;
    }
    
    addItem({ sku: sku.trim().toUpperCase(), quantity });
    setSku("");
    setQuantity(1);
  };

  return (
    <div className="bg-white rounded-xl shadow-sm border border-slate-200 overflow-hidden mb-6">
      <div className="bg-slate-50 px-6 py-4 border-b border-slate-200">
        <h3 className="font-semibold text-slate-800">Order Items</h3>
      </div>
      
      <div className="p-6">
        {items.length > 0 ? (
          <div className="mb-6 space-y-3">
            {items.map((item) => (
              <div key={item.sku} className="flex items-center justify-between p-3 bg-slate-50 rounded-lg border border-slate-100">
                <div className="flex-1 font-medium text-slate-700 flex flex-col sm:flex-row sm:gap-4 sm:items-center">
                  <span>{item.sku}</span>
                </div>
                <div className="flex items-center gap-4">
                  <input
                    type="number"
                    min="1"
                    className="w-20 px-2 py-1 border border-slate-300 rounded focus:outline-none focus:ring-2 focus:ring-indigo-500"
                    value={item.quantity}
                    onChange={(e) => updateQuantity(item.sku, parseInt(e.target.value) || 1)}
                  />
                  <button
                    type="button"
                    onClick={() => removeItem(item.sku)}
                    className="p-2 text-red-500 hover:bg-red-50 rounded-md transition-colors"
                    aria-label={`Remove ${item.sku}`}
                  >
                    <Trash2 className="w-5 h-5" />
                  </button>
                </div>
              </div>
            ))}
          </div>
        ) : (
          <div className="text-center py-8 text-slate-500 bg-slate-50 rounded-lg border border-dashed border-slate-300 mb-6">
            No items added yet. Add an item below.
          </div>
        )}

        {errorMsg && (
          <div className="mb-4 text-sm text-red-600 bg-red-50 p-2 border border-red-200 rounded">
            {errorMsg}
          </div>
        )}

        <div className="flex flex-wrap items-end gap-4 p-4 bg-slate-50 rounded-lg border border-slate-200">
          <div className="flex-1 min-w-[120px]">
            <label className="block text-sm font-medium text-slate-600 mb-1">SKU</label>
            <input
              type="text"
              placeholder="e.g. A100"
              className="w-full px-3 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 uppercase"
              value={sku}
              onChange={(e) => setSku(e.target.value)}
            />
          </div>
          <div className="w-24 min-w-[80px]">
            <label className="block text-sm font-medium text-slate-600 mb-1">Qty</label>
            <input
              type="number"
              min="1"
              className="w-full px-3 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
              value={quantity}
              onChange={(e) => setQuantity(parseInt(e.target.value) || 1)}
            />
          </div>
          <button
            type="button"
            onClick={handleAdd}
            className="px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg hover:bg-indigo-700 transition-colors flex items-center justify-center h-[42px] mt-auto"
          >
            <Plus className="w-5 h-5 mr-1" />
            Add
          </button>
        </div>
      </div>
    </div>
  );
}
