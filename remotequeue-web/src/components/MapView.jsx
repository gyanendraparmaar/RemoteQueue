import { MapContainer, TileLayer, Marker, Popup } from 'react-leaflet';
import { Link } from 'react-router-dom';
import { Users, Clock, Star } from 'lucide-react';
import 'leaflet/dist/leaflet.css';
import L from 'leaflet';

const icon = new L.Icon({
  iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
  iconRetinaUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
  shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
  iconSize: [25, 41],
  iconAnchor: [12, 41],
  popupAnchor: [1, -34],
});

export default function MapView({ businesses }) {
  const validBiz = businesses.filter(b => b.latitude && b.longitude);

  const center = validBiz.length > 0
    ? [validBiz[0].latitude, validBiz[0].longitude]
    : [28.6139, 77.209];

  return (
    <MapContainer center={center} zoom={12} className="h-[500px] w-full rounded-2xl z-0" scrollWheelZoom>
      <TileLayer
        attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
        url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
      />
      {validBiz.map(biz => (
        <Marker key={biz.id} position={[biz.latitude, biz.longitude]} icon={icon}>
          <Popup>
            <div className="min-w-[200px]">
              <Link to={`/business/${biz.id}`} className="text-base font-bold text-brand-600 hover:underline">
                {biz.name}
              </Link>
              <p className="text-xs text-gray-500 capitalize mt-0.5">{biz.type?.toLowerCase()} {biz.city && `— ${biz.city}`}</p>
              <div className="mt-2 flex items-center gap-3 text-xs">
                {biz.averageRating > 0 && (
                  <span className="flex items-center gap-1 font-semibold text-yellow-600">
                    <Star size={12} fill="currentColor" /> {biz.averageRating?.toFixed(1)}
                  </span>
                )}
                <span className="flex items-center gap-1 text-emerald-600 font-semibold">
                  <Users size={12} /> {biz.liveQueueCount || 0} in queue
                </span>
              </div>
              {biz.estimatedWaitMinutes > 0 && (
                <p className="text-xs text-gray-500 mt-1 flex items-center gap-1">
                  <Clock size={11} /> ~{biz.estimatedWaitMinutes} min wait
                </p>
              )}
              <Link to={`/business/${biz.id}`}
                className="mt-2 block rounded-lg bg-brand-600 px-3 py-1.5 text-center text-xs font-semibold text-white hover:bg-brand-700">
                View & Join Queue
              </Link>
            </div>
          </Popup>
        </Marker>
      ))}
    </MapContainer>
  );
}
