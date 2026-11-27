export interface Card {
  id: number;
  cardholderName: string;
  lastFour: string;
  network: string;
  creditLimit: number;
  currentBalance: number;
  availableCredit: number;
  status: 'ACTIVE' | 'FROZEN' | 'CLOSED';
}

export interface Transaction {
  id: number;
  cardId: number;
  description: string;
  category: string;
  amount: number;
  type: 'DEBIT' | 'CREDIT';
  transactionDate: string;
}

export interface Summary {
  cardId: number;
  currentBalance: number;
  availableCredit: number;
  totalSpentThisMonth: number;
  totalPaymentsThisMonth: number;
  transactionCount: number;
  spendingByCategory: Record<string, number>;
}

export interface PaymentRequest {
  cardId: number;
  amount: number;
  method: 'BANK_ACCOUNT' | 'DEBIT_CARD';
}

export interface Payment {
  id: number;
  cardId: number;
  amount: number;
  method: string;
  status: string;
  paymentDate: string;
  remainingBalance: number;
}
