import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../account-entity.test-samples';

import { AccountEntityFormService } from './account-entity-form.service';

describe('AccountEntity Form Service', () => {
  let service: AccountEntityFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(AccountEntityFormService);
  });

  describe('Service methods', () => {
    describe('createAccountEntityFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createAccountEntityFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            type: expect.any(Object),
            balance: expect.any(Object),
          }),
        );
      });

      it('passing IAccountEntity should create a new form with FormGroup', () => {
        const formGroup = service.createAccountEntityFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            type: expect.any(Object),
            balance: expect.any(Object),
          }),
        );
      });
    });

    describe('getAccountEntity', () => {
      it('should return NewAccountEntity for default AccountEntity initial value', () => {
        const formGroup = service.createAccountEntityFormGroup(sampleWithNewData);

        const accountEntity = service.getAccountEntity(formGroup) as any;

        expect(accountEntity).toMatchObject(sampleWithNewData);
      });

      it('should return NewAccountEntity for empty AccountEntity initial value', () => {
        const formGroup = service.createAccountEntityFormGroup();

        const accountEntity = service.getAccountEntity(formGroup) as any;

        expect(accountEntity).toMatchObject({});
      });

      it('should return IAccountEntity', () => {
        const formGroup = service.createAccountEntityFormGroup(sampleWithRequiredData);

        const accountEntity = service.getAccountEntity(formGroup) as any;

        expect(accountEntity).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IAccountEntity should not enable id FormControl', () => {
        const formGroup = service.createAccountEntityFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewAccountEntity should disable id FormControl', () => {
        const formGroup = service.createAccountEntityFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
