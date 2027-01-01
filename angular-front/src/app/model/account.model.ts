import { Customer } from './customer.model';

export interface Account {
  id: string;
  balance: number;
  createdAt: string;
  type: string;
  customerId: number;
  customer?: Customer;
}

export interface AccountRequest {
  balance: number;
  type: string;
  customerId: number;
}

export enum RequestStatus {
  SUCCESS = 'SUCCESS',
  ERROR = 'ERROR',
}

export interface AccountListState {
  accounts?: Account[];
  status: RequestStatus;
  errorMessage?: string;
}
