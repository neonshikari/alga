import { WifiOff } from 'lucide-react';
import { useOnlineStatus } from '../hooks/useOnlineStatus';
import { CopyDictionary } from '../utils/i18n';

interface OfflineIndicatorProps {
  copy: CopyDictionary;
}

export function OfflineIndicator({ copy }: OfflineIndicatorProps) {
  const isOnline = useOnlineStatus();

  if (isOnline) {
    return null;
  }

  return (
    <div
      role="status"
      aria-live="polite"
      className="flex items-center gap-2 rounded-xl border border-amber-200 dark:border-amber-800/70 bg-amber-50 dark:bg-amber-950/50 px-3.5 py-2.5 text-xs font-medium text-amber-900 dark:text-amber-200"
    >
      <WifiOff className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
      <span>{copy.offlineNotice}</span>
    </div>
  );
}
