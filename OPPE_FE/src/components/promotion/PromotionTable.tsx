import { useEffect, useState, Fragment } from 'react';
import type { Promotion } from '../../types/promotion';
import { CheckCircle2, XCircle, Tag, Loader2, AlertCircle, ChevronDown, ChevronRight } from 'lucide-react';
import { api } from '../../services/HttpPricingApi';

export function PromotionTable() {
  const [promotions, setPromotions] = useState<Promotion[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [expandedId, setExpandedId] = useState<string | null>(null);

  useEffect(() => {
    api.getPromotions()
      .then(setPromotions)
      .catch(err => setError(err.message || 'Failed to load promotions'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return (
      <div className="bg-white rounded-xl shadow-sm border border-slate-200 p-8 flex flex-col items-center justify-center">
        <Loader2 className="w-8 h-8 text-indigo-500 animate-spin mb-4" />
        <p className="text-slate-500">Loading active promotions...</p>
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
        <Tag className="w-5 h-5 text-indigo-600 mr-2" />
        <h3 className="font-semibold text-slate-800">Active Promotions</h3>
      </div>
      
      <div className="overflow-x-auto">
        <table className="w-full text-left text-sm text-slate-600">
          <thead className="text-xs text-slate-500 uppercase bg-slate-50 border-b border-slate-200">
            <tr>
              <th className="px-6 py-3 w-8"></th>
              <th className="px-6 py-3">Type</th>
              <th className="px-6 py-3">Description</th>
              <th className="px-6 py-3">Status</th>
            </tr>
          </thead>
          <tbody>
            {promotions.length === 0 ? (
              <tr>
                <td colSpan={4} className="px-6 py-8 text-center text-slate-500 bg-slate-50 border-b border-slate-100">
                  No promotions have been configured yet.
                </td>
              </tr>
            ) : (
              promotions.map((promo) => (
                <Fragment key={promo.id}>
                  <tr 
                    className="border-b border-slate-100 cursor-pointer hover:bg-slate-50/50 transition-colors"
                    onClick={() => setExpandedId(expandedId === promo.id ? null : promo.id)}
                  >
                    <td className="px-6 py-4">
                      {expandedId === promo.id ? <ChevronDown className="w-4 h-4" /> : <ChevronRight className="w-4 h-4" />}
                    </td>
                    <td className="px-6 py-4 font-medium text-slate-900 whitespace-nowrap">
                      {promo.type}
                    </td>
                    <td className="px-6 py-4">
                      {promo.description}
                    </td>
                    <td className="px-6 py-4">
                      {promo.isActive ? (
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
                  {expandedId === promo.id && (
                    <tr className="bg-slate-50 border-b border-slate-100">
                      <td colSpan={4} className="px-6 py-4">
                        <div className="pl-6">
                          <h4 className="text-xs font-semibold uppercase text-slate-500 mb-2">Rule Configuration</h4>
                          {promo.config && Object.keys(promo.config).length > 0 ? (
                            <pre className="bg-slate-800 text-slate-50 p-4 rounded-lg overflow-x-auto text-xs font-mono">
                              {JSON.stringify(promo.config, null, 2)}
                            </pre>
                          ) : (
                            <p className="text-slate-500 italic text-sm">No specific configuration rule assigned.</p>
                          )}
                        </div>
                      </td>
                    </tr>
                  )}
                </Fragment>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
