import { ICategoryEntity, NewCategoryEntity } from './category-entity.model';

export const sampleWithRequiredData: ICategoryEntity = {
  id: 12432,
  name: 'before obsess',
  transactionType: 'EXPENSE',
};

export const sampleWithPartialData: ICategoryEntity = {
  id: 13760,
  name: 'gleefully freely',
  transactionType: 'EXPENSE',
};

export const sampleWithFullData: ICategoryEntity = {
  id: 14077,
  name: 'fencing',
  transactionType: 'EXPENSE',
};

export const sampleWithNewData: NewCategoryEntity = {
  name: 'oof fondly',
  transactionType: 'INCOME',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
