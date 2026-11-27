import { Link } from 'react-router-dom';
import type { Card } from '../types';

export const formatMoney = (value: number): string =>
  new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(value);

interface Props {
  card: Card;
}

export default function CardTile({ card }: Props) {
  const usedPercent = Math.min(100, Math.round((card.currentBalance / card.creditLimit) * 100));

  return (
    <Link to={`/cards/${card.id}`} className="card-tile">
      <div className="card-tile-top">
        <span className="card-network">{card.network}</span>
        <span className={`card-status status-${card.status.toLowerCase()}`}>{card.status}</span>
      </div>
      <div className="card-number">•••• •••• •••• {card.lastFour}</div>
      <div className="card-holder">{card.cardholderName}</div>
      <div className="card-balance-row">
        <div>
          <div className="label">Current balance</div>
          <div className="balance">{formatMoney(card.currentBalance)}</div>
        </div>
        <div className="available">
          <div className="label">Available</div>
          <div>{formatMoney(card.availableCredit)}</div>
        </div>
      </div>
      <div className="usage-bar" aria-label={`${usedPercent}% of limit used`}>
        <div className="usage-fill" style={{ width: `${usedPercent}%` }} />
      </div>
      <div className="usage-caption">
        {formatMoney(card.currentBalance)} of {formatMoney(card.creditLimit)} limit
      </div>
    </Link>
  );
}
