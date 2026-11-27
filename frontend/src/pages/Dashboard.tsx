import { useEffect, useState } from 'react';
import { apiErrorMessage, fetchCards } from '../api/client';
import type { Card } from '../types';
import CardTile, { formatMoney } from '../components/CardTile';

export default function Dashboard() {
  const [cards, setCards] = useState<Card[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchCards()
      .then(setCards)
      .catch((err) => setError(apiErrorMessage(err)))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <p className="muted">Loading your cards…</p>;
  if (error) return <p className="form-error">{error}</p>;

  const totalBalance = cards.reduce((sum, card) => sum + card.currentBalance, 0);
  const totalAvailable = cards.reduce((sum, card) => sum + card.availableCredit, 0);

  return (
    <section>
      <div className="page-heading">
        <h1>Your cards</h1>
        <p className="muted">
          Total balance {formatMoney(totalBalance)} · {formatMoney(totalAvailable)} available across{' '}
          {cards.length} cards
        </p>
      </div>
      <div className="card-grid">
        {cards.map((card) => (
          <CardTile key={card.id} card={card} />
        ))}
      </div>
    </section>
  );
}
