import { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { apiErrorMessage, fetchCard, fetchSummary, fetchTransactions } from '../api/client';
import type { Card, Payment, Summary, Transaction } from '../types';
import { formatMoney } from '../components/CardTile';
import PaymentForm from '../components/PaymentForm';

export default function CardDetails() {
  const { id } = useParams<{ id: string }>();
  const cardId = Number(id);

  const [card, setCard] = useState<Card | null>(null);
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [summary, setSummary] = useState<Summary | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [confirmation, setConfirmation] = useState<string | null>(null);

  const load = useCallback(async () => {
    try {
      const [cardData, txData, summaryData] = await Promise.all([
        fetchCard(cardId),
        fetchTransactions(cardId),
        fetchSummary(cardId),
      ]);
      setCard(cardData);
      setTransactions(txData);
      setSummary(summaryData);
      setError(null);
    } catch (err) {
      setError(apiErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [cardId]);

  useEffect(() => {
    setLoading(true);
    void load();
  }, [load]);

  const handlePaymentComplete = (payment: Payment) => {
    setConfirmation(
      `Payment of ${formatMoney(payment.amount)} received. New balance: ${formatMoney(payment.remainingBalance)}.`,
    );
    void load();
  };

  if (loading) return <p className="muted">Loading card details…</p>;
  if (error) return <p className="form-error">{error}</p>;
  if (!card || !summary) return <p className="muted">Card not found.</p>;

  const formatDate = (iso: string) =>
    new Date(iso).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });

  return (
    <section>
      <Link to="/" className="back-link">
        ← All cards
      </Link>
      <div className="page-heading">
        <h1>
          {card.network} •••• {card.lastFour}
        </h1>
        <p className="muted">{card.cardholderName}</p>
      </div>

      {confirmation && <p className="confirmation">{confirmation}</p>}

      <div className="details-layout">
        <div className="details-main">
          <div className="summary-strip">
            <div>
              <div className="label">Balance</div>
              <div className="summary-value">{formatMoney(summary.currentBalance)}</div>
            </div>
            <div>
              <div className="label">Available credit</div>
              <div className="summary-value">{formatMoney(summary.availableCredit)}</div>
            </div>
            <div>
              <div className="label">Spent this month</div>
              <div className="summary-value">{formatMoney(summary.totalSpentThisMonth)}</div>
            </div>
            <div>
              <div className="label">Paid this month</div>
              <div className="summary-value">{formatMoney(summary.totalPaymentsThisMonth)}</div>
            </div>
          </div>

          {Object.keys(summary.spendingByCategory).length > 0 && (
            <div className="category-list">
              <h3>Spending by category (this month)</h3>
              <ul>
                {Object.entries(summary.spendingByCategory)
                  .sort((a, b) => b[1] - a[1])
                  .map(([category, amount]) => (
                    <li key={category}>
                      <span>{category}</span>
                      <span>{formatMoney(amount)}</span>
                    </li>
                  ))}
              </ul>
            </div>
          )}

          <h3>Recent activity</h3>
          <table className="tx-table">
            <thead>
              <tr>
                <th>Date</th>
                <th>Description</th>
                <th>Category</th>
                <th className="amount-col">Amount</th>
              </tr>
            </thead>
            <tbody>
              {transactions.map((tx) => (
                <tr key={tx.id}>
                  <td>{formatDate(tx.transactionDate)}</td>
                  <td>{tx.description}</td>
                  <td>{tx.category}</td>
                  <td className={`amount-col ${tx.type === 'CREDIT' ? 'credit' : ''}`}>
                    {tx.type === 'CREDIT' ? '−' : ''}
                    {formatMoney(tx.amount)}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        <aside className="details-side">
          <PaymentForm
            cardId={card.id}
            currentBalance={card.currentBalance}
            onPaymentComplete={handlePaymentComplete}
          />
        </aside>
      </div>
    </section>
  );
}
