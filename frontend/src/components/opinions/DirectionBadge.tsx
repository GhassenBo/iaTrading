import { Badge } from '../ui/Badge';
import { cn, directionColor } from '../../lib/utils';

export function DirectionBadge({ direction, className }: { direction: string; className?: string }) {
  return <Badge className={cn(directionColor(direction), 'border', className)}>{direction}</Badge>;
}
