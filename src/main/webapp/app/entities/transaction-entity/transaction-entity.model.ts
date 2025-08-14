import dayjs from 'dayjs/esm';
import { IAccountEntity } from 'app/entities/account-entity/account-entity.model';
import { ICategoryEntity } from 'app/entities/category-entity/category-entity.model';
import { TransactionType } from 'app/entities/enumerations/transaction-type.model';

export interface ITransactionEntity {
  id: number;
  amount?: number | null;
  date?: dayjs.Dayjs | null;
  description?: string | null;
  type?: keyof typeof TransactionType | null;
  account?: Pick<IAccountEntity, 'id' | 'name'> | null;
  category?: Pick<ICategoryEntity, 'id' | 'name'> | null;
}

export type NewTransactionEntity = Omit<ITransactionEntity, 'id'> & { id: null };
