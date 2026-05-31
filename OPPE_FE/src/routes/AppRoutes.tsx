import { Routes, Route } from 'react-router-dom';
import { Layout } from '../components/Layout';
import OrderPage from '../pages/OrderPage';
import PromotionsPage from '../pages/PromotionsPage';

export function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<Layout />}>
        <Route index element={<OrderPage />} />
        <Route path="promotions" element={<PromotionsPage />} />
      </Route>
    </Routes>
  );
}
