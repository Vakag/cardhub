import { useState } from 'react';
import type { FormEvent } from 'react';
import { apiErrorMessage, makePayment } from '../api/client';
import type { Payment } from '../types';
import { formatMoney } from './CardTile';

interface Props {
  cardId: number;
  currentBalance: number;
  onPaymentComplete: (payment: Payment) => void;
}

export default function PaymentForm({ cardId, currentBalance, onPaymentComplete }: Props) {
  const [amount, setAmount] = useState('');
  const [method, setMethod] = useState<'BANK_ACCOUNT' | 'DEBIT_CARD'>('BANK_ACCOUNT');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const payFullBalance = () => setAmount(currentBalance.toFixed(2));

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    setError(null);

    const parsed = Number.parseFloat(amount);
    if (Number.isNaN(parsed) || parsed <= 0) {
      setError('Enter an amount greater than zero.');
      return;
    }

    setSubmitting(true);
    try {
      const payment = await makePayment({ cardId, amount: parsed, method });
      setAmount('');
      onPaymentComplete(payment);
    } catch (err) {
      setError(apiErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form className="payment-form" onSubmit={handleSubmit}>
      <h3>Make a payment</h3>
      <label>
        Amount (USD)
        <input
          type="number"
          min="0.01"
          step="0.01"
          value={amount}
          onChange={(e) => setAmount(e.target.value)}
          placeholder="0.00"
          required
        />
      </label>
      <button type="button" className="link-button" onClick={payFullBalance}>
        Pay full balance ({formatMoney(currentBalance)})
      </button>
      <label>
        Pay from
        <select value={method} onChange={(e) => setMethod(e.target.value as typeof method)}>
          <option value="BANK_ACCOUNT">Bank account</option>
          <option value="DEBIT_CARD">Debit card</option>
        </select>
      </label>
      {error && <p className="form-error">{error}</p>}
      <button type="submit" className="primary-button" disabled={submitting}>
        {submitting ? 'Processing…' : 'Submit payment'}
      </button>
    </form>
  );
}
