import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { Package, Clock, Search, HelpCircle } from 'lucide-react';

function UserOrders({ user }) {
  const [orders, setOrders] = useState([]);
  
  // Guest Tracking Search Form Fields
  const [guestOrderId, setGuestOrderId] = useState('');
  const [guestPhone, setGuestPhone] = useState('');
  const [trackedOrder, setTrackedOrder] = useState(null);
  const [searchError, setSearchError] = useState('');

  useEffect(() => {
    // Only pull automatically if a connected user is provided via props
    if (user && user.username) {
      axios.get(`http://localhost:8082/api/orders/all`)
        .then(res => {
          const myOrders = res.data.filter(o => o.username === user.username);
          setOrders(myOrders.sort((a, b) => b.id - a.id));
        });
    }
  }, [user]);

  // Handle Lookup for Non-Registered Clients
  const handleGuestTrackingSearch = async (e) => {
    e.preventDefault();
    setSearchError('');
    setTrackedOrder(null);

    try {
      const res = await axios.get(`http://localhost:8082/api/orders/all`);
      // Validate tracking details by looking for matching Order ID AND Guest Phone Number
      const matchingOrder = res.data.find(o => 
        o.id.toString() === guestOrderId.trim() && 
        o.phoneNumber === guestPhone.trim()
      );

      if (matchingOrder) {
        setTrackedOrder(matchingOrder);
      } else {
        setSearchError("No order found matching this specific ID and Phone Number verification combo.");
      }
    } catch (err) {
      setSearchError("Server connection error during look up.");
    }
  };

  // ================= VIEW A: CONNECTED USER HISTORIC PANELS =================
  if (user) {
    return (
      <div className="bg-white p-6 rounded-xl shadow-sm border border-slate-100 max-w-4xl mx-auto">
        <h2 className="text-2xl font-black mb-6 flex items-center gap-2">
          <Package className="text-blue-600" /> My Purchase History
        </h2>
        
        <div className="space-y-4">
          {orders.length === 0 ? (
            <p className="text-slate-400 text-center py-10">No orders found yet. Start shopping!</p>
          ) : (
            orders.map(order => (
              <div key={order.id} className="p-5 border border-slate-100 rounded-xl bg-slate-50/30">
                <div className="flex justify-between items-start mb-4">
                  <div>
                    <p className="font-black text-slate-800 text-lg">Order #{order.id}</p>
                    <p className="text-xs text-slate-400 flex items-center gap-1">
                      <Clock size={12} /> {new Date(order.orderDate).toLocaleDateString()}
                    </p>
                  </div>
                  <div className="text-right">
                    <p className="font-black text-blue-600 text-xl">{order.totalPrice} TND</p>
                    <span className={`text-[10px] px-3 py-1 rounded-full font-bold uppercase tracking-wider ${
                      order.status === 'SHIPPED' || order.status === 'CONFIRMED' ? 'bg-green-100 text-green-600' : 'bg-amber-100 text-amber-600'
                    }`}>
                      {order.status}
                    </span>
                  </div>
                </div>

                <div className="border-t border-slate-200 pt-3">
                  <p className="text-[10px] font-bold text-slate-400 uppercase mb-2">Items Purchased:</p>
                  <div className="flex flex-wrap gap-2">
                    {order.items && order.items.map((item, idx) => (
                      <span key={idx} className="bg-white border border-slate-200 px-3 py-1 rounded-lg text-xs font-medium text-slate-600">
                        {item.quantity}x {item.productName}
                      </span>
                    ))}
                  </div>
                </div>
              </div>
            ))
          )}
        </div>
      </div>
    );
  }

  // ================= VIEW B: DISCONNECTED CLIENT GUEST PORTAL =================
  return (
    <div className="max-w-md mx-auto my-10 p-6 bg-white rounded-xl shadow-md border border-slate-100">
      <h2 className="text-xl font-black text-slate-800 mb-2 flex items-center gap-2">
        <Search className="text-blue-600" /> Track Guest Order
      </h2>
      <p className="text-xs text-slate-400 mb-6">Type your unique verification credentials below to monitor shipping updates.</p>
      
      <form onSubmit={handleGuestTrackingSearch} className="space-y-4">
        <div>
          <label className="text-xs font-bold text-slate-500 uppercase">Order Tracking ID</label>
          <input 
            type="text" 
            value={guestOrderId} 
            onChange={e => setGuestOrderId(e.target.value)} 
            className="w-full border p-3 rounded-xl mt-1 text-sm outline-none focus:border-blue-500" 
            placeholder="e.g., 21" 
            required 
          />
        </div>
        <div>
          <label className="text-xs font-bold text-slate-500 uppercase">Checkout Phone Number</label>
          <input 
            type="text" 
            value={guestPhone} 
            onChange={e => setGuestPhone(e.target.value)} 
            className="w-full border p-3 rounded-xl mt-1 text-sm outline-none focus:border-blue-500" 
            placeholder="e.g., 98765434" 
            required 
          />
        </div>
        <button type="submit" className="w-full bg-blue-600 text-white py-3 rounded-xl font-black text-sm hover:bg-blue-700 transition-colors">
          Verify & Track Status
        </button>
      </form>

      {searchError && <p className="text-red-500 text-xs font-bold mt-4 text-center">{searchError}</p>}

      {trackedOrder && (
        <div className="mt-6 p-4 bg-blue-50/50 border border-blue-100 rounded-xl">
          <div className="flex justify-between items-center mb-2">
            <span className="text-sm font-black text-slate-800">Order #{trackedOrder.id} Found</span>
            <span className="text-xs px-2 py-0.5 rounded font-black bg-blue-600 text-white uppercase">{trackedOrder.status}</span>
          </div>
          <p className="text-xs text-slate-600">Total Price: <span className="font-bold text-slate-900">{trackedOrder.totalPrice} TND</span></p>
          <p className="text-xs text-slate-600 mt-1">Date: {new Date(trackedOrder.orderDate).toLocaleDateString()}</p>
        </div>
      )}
    </div>
  );
}

export default UserOrders;