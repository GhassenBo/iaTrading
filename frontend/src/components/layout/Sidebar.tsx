import { NavLink } from 'react-router-dom';
import { LayoutDashboard, Briefcase, Brain, Bell, Newspaper, Link2, Settings, Activity } from 'lucide-react';
import { cn } from '../../lib/utils';

const nav = [
  { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/positions', label: 'Positions', icon: Briefcase },
  { to: '/opinions', label: 'Opinions', icon: Brain },
  { to: '/alerts', label: 'Alerts', icon: Bell },
  { to: '/news', label: 'News', icon: Newspaper },
  { to: '/onchain', label: 'On-chain', icon: Link2 },
  { to: '/settings', label: 'Settings', icon: Settings },
];

export function Sidebar() {
  return (
    <aside className="w-56 shrink-0 border-r border-gray-800 bg-gray-950 flex flex-col">
      <div className="px-4 py-5 flex items-center gap-2 border-b border-gray-800">
        <Activity className="text-brand" size={22} />
        <div>
          <div className="text-sm font-bold tracking-tight">Crypto AI</div>
          <div className="text-xs text-gray-500">v2 analyst</div>
        </div>
      </div>
      <nav className="flex-1 p-2 space-y-0.5">
        {nav.map(({ to, label, icon: Icon }) => (
          <NavLink
            key={to}
            to={to}
            className={({ isActive }) => cn(
              'flex items-center gap-3 rounded-md px-3 py-2 text-sm font-medium transition',
              isActive
                ? 'bg-gray-800 text-white'
                : 'text-gray-400 hover:text-gray-100 hover:bg-gray-800/60'
            )}
          >
            <Icon size={16} />
            {label}
          </NavLink>
        ))}
      </nav>
      <div className="p-3 text-xs text-gray-600 border-t border-gray-800">
        Personal use only
      </div>
    </aside>
  );
}
