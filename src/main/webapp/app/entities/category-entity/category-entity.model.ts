import { TransactionType } from 'app/entities/enumerations/transaction-type.model';

export interface ICategoryEntity {
  id: number;
  name?: string | null;
  transactionType?: keyof typeof TransactionType | null;
}

export type NewCategoryEntity = Omit<ICategoryEntity, 'id'> & { id: null };
