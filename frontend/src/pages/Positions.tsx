import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Api } from '../lib/api';
import { Card } from '../components/ui/Card';
import { Button } from '../components/ui/Button';
import { Table, Thead, Th, Tr, Td } from '../components/ui/Table';
import { PositionRow } from '../components/positions/PositionRow';
import { OpenPositionDialog } from '../components/positions/OpenPositionDialog';
import { EmptyState } from '../components/ui/EmptyState';
import { Spinner } from '../components/ui/Spinner';
import { Briefcase, Plus } from 'lucide-react';
import { formatPrice, formatPnl, pnlColor, sideColor, formatRelative } from '../lib/utils';

export function Positions() {
  const [openDialog, setOpenDialog] = useState(false);
  const openQuery = useQuery({
    queryKey: ['positions', 'open'],
    queryFn: () => Api.positions('open'),
    refetchInterval: 5_000,
  });
  const closedQuery = useQuery({
    queryKey: ['positions', 'closed'],
    queryFn: () => Api.positions('closed'),
    refetchInterval: 30_000,
  });

  return (
    <div className="p-4 space-y-4">
      <Card
        title="Open positions"
        action={
          <Button variant="primary" onClick={() => setOpenDialog(true)}>
            <Plus size={14} /> Open new
          </Button>
        }
        bodyClassName="p-0"
      >
        {openQuery.isLoading ? (
          <div className="flex items-center justify-center h-32"><Spinner /></div>
        ) : (openQuery.data?.length ?? 0) === 0 ? (
          <EmptyState icon={<Briefcase size={32} />} title="No open positions" description="Use /buy in Telegram or click Open new" />
        ) : (
          <Table>
            <Thead>
              <tr>
                <Th>ID</Th><Th>Symbol</Th><Th>Side</Th><Th>Entry</Th><Th>Qty</Th>
                <Th>Current</Th><Th>P&L</Th><Th>P&L %</Th><Th>Stop</Th><Th>Target</Th>
                <Th>Opened</Th><Th>Via</Th><Th></Th>
              </tr>
            </Thead>
            <tbody>
              {openQuery.data!.map(p => <PositionRow key={p.id} p={p} />)}
            </tbody>
          </Table>
        )}
      </Card>

      <Card title="History (closed positions)" bodyClassName="p-0">
        {closedQuery.isLoading ? (
          <div className="flex items-center justify-center h-32"><Spinner /></div>
        ) : (closedQuery.data?.length ?? 0) === 0 ? (
          <EmptyState title="No closed positions yet" />
        ) : (
          <Table>
            <Thead>
              <tr>
                <Th>ID</Th><Th>Symbol</Th><Th>Side</Th><Th>Entry</Th><Th>Exit</Th><Th>Qty</Th>
                <Th>Realised P&L</Th><Th>Opened</Th><Th>Closed</Th>
              </tr>
            </Thead>
            <tbody>
              {closedQuery.data!.map(p => (
                <Tr key={p.id}>
                  <Td>#{p.id}</Td>
                  <Td className="font-semibold">{p.symbol}</Td>
                  <Td className={sideColor(p.side)}>{p.side}</Td>
                  <Td>{formatPrice(p.entryPrice)}</Td>
                  <Td>{p.exitPrice != null ? formatPrice(p.exitPrice) : '–'}</Td>
                  <Td>{formatPrice(p.quantity, 6)}</Td>
                  <Td className={pnlColor(p.realizedPnl)}>{formatPnl(p.realizedPnl)}</Td>
                  <Td className="text-xs text-gray-500">{formatRelative(p.entryAt)}</Td>
                  <Td className="text-xs text-gray-500">{formatRelative(p.exitAt)}</Td>
                </Tr>
              ))}
            </tbody>
          </Table>
        )}
      </Card>

      <OpenPositionDialog open={openDialog} onClose={() => setOpenDialog(false)} />
    </div>
  );
}
