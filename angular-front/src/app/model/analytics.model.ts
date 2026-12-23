export interface AccountAnalytics {
  accountId: string;
  operationCount: number;
  totalDebit: number;
  totalCredit: number;
  netFlow: number;
}

export type OperationType = 'DEBIT' | 'CREDIT';

export interface OperationRequest {
  type: OperationType;
  amount: number;
  description?: string;
}

export interface OperationResponse {
  id: number;
  accountId: string;
  type: OperationType;
  amount: number;
  description?: string;
  operationDate: string;
}

export interface TransferRequest {
  sourceAccountId: string;
  destinationAccountId: string;
  amount: number;
  description?: string;
}
