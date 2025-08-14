import { AccountType } from 'app/entities/enumerations/account-type.model';

export interface IAccountEntity {
  id: number;
  name?: string | null;
  type?: keyof typeof AccountType | null;
  balance?: number | null;
}

export type NewAccountEntity = Omit<IAccountEntity, 'id'> & { id: null };
