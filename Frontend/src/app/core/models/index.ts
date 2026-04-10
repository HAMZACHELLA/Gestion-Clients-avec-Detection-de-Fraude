export interface User {
  id?: string;
  email: string;
  name: string;
  role: string;
}

export interface CustomerApiDto {
  id: string;
  name: string;
  email: string;
  adress?: string | null;
  address?: string | null;
  dateOfBirth: string;
}

export interface Customer {
  id: string;
  name: string;
  email: string;
  address: string;
  dateOfBirth: string;
}

export interface CustomerPayload {
  name: string;
  email: string;
  address: string;
  dateOfBirth: string;
  registeredDate?: string;
}

export interface BillingInfo {
  id: string;
  customerId: string;
  amount: number;
  currency: string;
  status: 'pending' | 'paid' | 'failed';
  dueDate: string;
  paidDate?: string;
  invoiceNumber: string;
  createdAt: string;
}

export interface AnalyticsData {
  customerId: string;
  status: 'fraud' | 'passed';
  reasons: string[];
}

export interface AuthResponse {
  token: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  address: string;
  dateOfBirth: string;
}
