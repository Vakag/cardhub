import axios from 'axios';
import type { Card, Payment, PaymentRequest, Summary, Transaction } from '../types';

// Requests go to /api and are proxied to the backend by Vite
// (see vite.config.ts), so no base URL juggling is needed.
const http = axios.create({ baseURL: '/api' });

export async function fetchCards(): Promise<Card[]> {
  const { data } = await http.get<Card[]>('/cards');
  return data;
}

export async function fetchCard(id: number): Promise<Card> {
  const { data } = await http.get<Card>(`/cards/${id}`);
  return data;
}

export async function fetchTransactions(cardId: number): Promise<Transaction[]> {
  const { data } = await http.get<Transaction[]>(`/cards/${cardId}/transactions`);
  return data;
}

export async function fetchSummary(cardId: number): Promise<Summary> {
  const { data } = await http.get<Summary>(`/cards/${cardId}/summary`);
  return data;
}

export async function makePayment(request: PaymentRequest): Promise<Payment> {
  const { data } = await http.post<Payment>('/payments', request);
  return data;
}

/** Pulls a readable message out of an API error (RFC 7807 ProblemDetail). */
export function apiErrorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    const detail = (error.response?.data as { detail?: string } | undefined)?.detail;
    return detail ?? error.message;
  }
  return 'Something went wrong. Please try again.';
}
