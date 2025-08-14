import dayjs from 'dayjs/esm';

import { ITransactionEntity, NewTransactionEntity } from './transaction-entity.model';

export const sampleWithRequiredData: ITransactionEntity = {
  id: 17903,
  amount: 28206.82,
  date: dayjs('2025-07-31T14:24'),
  type: 'INCOME',
};

export const sampleWithPartialData: ITransactionEntity = {
  id: 14802,
  amount: 15747.16,
  date: dayjs('2025-07-31T19:21'),
  type: 'INCOME',
};

export const sampleWithFullData: ITransactionEntity = {
  id: 1519,
  amount: 30782.05,
  date: dayjs('2025-08-01T04:10'),
  description: 'quick-witted prioritize',
  type: 'EXPENSE',
};

export const sampleWithNewData: NewTransactionEntity = {
  amount: 7254.01,
  date: dayjs('2025-07-31T19:24'),
  type: 'EXPENSE',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
