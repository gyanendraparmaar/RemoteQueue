import { Routes, Route } from 'react-router-dom';
import Navbar from './components/Navbar';
import ProtectedRoute from './components/ProtectedRoute';
import Landing from './pages/Landing';
import Login from './pages/Login';
import Register from './pages/Register';
import Browse from './pages/customer/Browse';
import BusinessDetail from './pages/customer/BusinessDetail';
import QueueStatus from './pages/customer/QueueStatus';
import MyQueues from './pages/customer/MyQueues';
import OwnerDashboard from './pages/owner/Dashboard';
import QueueManagement from './pages/owner/QueueManagement';
import Analytics from './pages/owner/Analytics';
import TVDisplay from './pages/display/TVDisplay';

export default function App() {
  return (
    <div className="min-h-screen bg-surface-50 dark:bg-surface-950 transition-colors duration-300">
      <Routes>
        {/* TV Display has no navbar — it's fullscreen for waiting area screens */}
        <Route path="/display/:businessId" element={<TVDisplay />} />

        <Route path="*" element={
          <>
            <Navbar />
            <Routes>
              <Route path="/" element={<Landing />} />
              <Route path="/login" element={<Login />} />
              <Route path="/register" element={<Register />} />
              <Route path="/browse" element={<Browse />} />
              <Route path="/business/:id" element={<BusinessDetail />} />
              <Route path="/queue/:entryId" element={
                <ProtectedRoute><QueueStatus /></ProtectedRoute>
              } />
              <Route path="/my-queues" element={
                <ProtectedRoute roles={['CUSTOMER']}><MyQueues /></ProtectedRoute>
              } />
              <Route path="/owner/dashboard" element={
                <ProtectedRoute roles={['BUSINESS_OWNER']}><OwnerDashboard /></ProtectedRoute>
              } />
              <Route path="/owner/queue" element={
                <ProtectedRoute roles={['BUSINESS_OWNER', 'STAFF']}><QueueManagement /></ProtectedRoute>
              } />
              <Route path="/owner/analytics" element={
                <ProtectedRoute roles={['BUSINESS_OWNER']}><Analytics /></ProtectedRoute>
              } />
            </Routes>
          </>
        } />
      </Routes>
    </div>
  );
}
