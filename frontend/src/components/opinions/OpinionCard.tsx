import { useState } from 'react';
import type { Opinion } from '../../lib/types';
import { DirectionBadge } from './DirectionBadge';
import { Badge } from '../ui/Badge';
import { cn, formatRelative, levelColor } from '../../lib/utils';
import { ChevronDown, ChevronUp, Zap, Calendar } from 'lucide-react';

export function OpinionCard({ opinion }: { opinion: Opinion }) {
  const [expanded, setExpanded] = useState(false);

  return (
    <div className="card">
      <button
        onClick={() => setExpanded((e) => !e)}
        className="w-full flex items-center justify-between p-4 hover:bg-gray-800/30 transition"
      >
        <div className="flex items-center gap-3">
          {opinion.trigger === 'OPPORTUNITY_DETECTOR'
            ? <Zap className="text-warning" size={16} />
            : <Calendar className="text-gray-400" size={16} />}
          <div className="font-semibold">{opinion.symbol}</div>
          <DirectionBadge direction={opinion.direction} />
          <Badge className={cn(levelColor(opinion.alertLevel), 'border')}>{opinion.alertLevel}</Badge>
          <span className="text-xs text-gray-400">confidence {opinion.confidence}</span>
          <span className="text-xs text-gray-500">{opinion.horizon}</span>
        </div>
        <div className="flex items-center gap-2 text-xs text-gray-500">
          {formatRelative(opinion.createdAt)}
          {expanded ? <ChevronUp size={16} /> : <ChevronDown size={16} />}
        </div>
      </button>

      {expanded && (
        <div className="px-4 pb-4 space-y-3 border-t border-gray-800/50 pt-3">
          {opinion.triggerReason && (
            <div>
              <div className="label mb-1">Trigger reason</div>
              <pre className="text-xs whitespace-pre-wrap text-gray-300 bg-gray-950 border border-gray-800 rounded p-2">
                {opinion.triggerReason}
              </pre>
            </div>
          )}

          {opinion.keySignals?.length > 0 && (
            <div>
              <div className="label mb-1">Key signals</div>
              <ul className="text-sm space-y-1 list-disc list-inside text-gray-200">
                {opinion.keySignals.map((s, i) => <li key={i}>{s}</li>)}
              </ul>
            </div>
          )}

          <div>
            <div className="label mb-1">Reasoning</div>
            <p className="text-sm text-gray-200 whitespace-pre-wrap">{opinion.reasoning}</p>
          </div>

          {opinion.targetZones?.length > 0 && (
            <div className="flex gap-4 text-xs">
              <div><span className="text-gray-500">Targets:</span> {opinion.targetZones.join(' / ')}</div>
              {opinion.invalidationLevel != null && (
                <div><span className="text-gray-500">Invalidation:</span> {opinion.invalidationLevel}</div>
              )}
            </div>
          )}

          {opinion.positionAdvice && opinion.positionAdvice.length > 0 && (
            <div>
              <div className="label mb-1">Position advice</div>
              <div className="space-y-2">
                {opinion.positionAdvice.map((a, i) => (
                  <div key={i} className="bg-gray-950 border border-gray-800 rounded p-2 text-sm">
                    <div className="font-medium">#{a.position_id} → {a.action.toUpperCase()} <span className="text-xs text-gray-500">(conf {a.confidence})</span></div>
                    <div className="text-gray-300 mt-1">{a.rationale}</div>
                    {(a.suggested_stop != null || a.suggested_target != null) && (
                      <div className="text-xs text-gray-400 mt-1">
                        {a.suggested_stop != null && <>Suggested stop: {a.suggested_stop} </>}
                        {a.suggested_target != null && <>Suggested target: {a.suggested_target}</>}
                      </div>
                    )}
                  </div>
                ))}
              </div>
            </div>
          )}

          {opinion.entryOpportunity && (
            <div>
              <div className="label mb-1">Entry opportunity</div>
              <div className="bg-gray-950 border border-gray-800 rounded p-2 text-sm">
                <div className="font-medium">{opinion.entryOpportunity.side.toUpperCase()} — R/R {opinion.entryOpportunity.risk_reward}, conf {opinion.entryOpportunity.confidence}</div>
                <div className="text-xs text-gray-400 mt-1">
                  Zone {opinion.entryOpportunity.entry_zone.join(' – ')} · Stop {opinion.entryOpportunity.stop} · Targets {opinion.entryOpportunity.targets.join(' / ')}
                </div>
                <div className="text-gray-300 mt-1">{opinion.entryOpportunity.rationale}</div>
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
