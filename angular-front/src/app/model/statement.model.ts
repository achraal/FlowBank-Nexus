export interface BankStatementLine {
  id: number;
  operationDate: string;
  type: 'DEBIT' | 'CREDIT';
  amount: number;
  description: string;
}

export interface BankStatement {
  id: number;
  accountId: string;
  customerId: number;
  period: string;
  openingBalance: number;
  closingBalance: number;
  totalDebit: number;
  totalCredit: number;
  operationCount: number;
  generatedAt: string;
  lines: BankStatementLine[];
}
