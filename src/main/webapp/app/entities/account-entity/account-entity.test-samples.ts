import { IAccountEntity, NewAccountEntity } from './account-entity.model';

export const sampleWithRequiredData: IAccountEntity = {
  id: 32483,
  name: 'kindheartedly understated',
  type: 'BANK',
  balance: 15767.17,
};

export const sampleWithPartialData: IAccountEntity = {
  id: 16797,
  name: 'populist narrow hence',
  type: 'WALLET',
  balance: 21265.75,
};

export const sampleWithFullData: IAccountEntity = {
  id: 22849,
  name: 'physical incidentally',
  type: 'BANK',
  balance: 19841.03,
};

export const sampleWithNewData: NewAccountEntity = {
  name: 'lively',
  type: 'BANK',
  balance: 7086.31,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
