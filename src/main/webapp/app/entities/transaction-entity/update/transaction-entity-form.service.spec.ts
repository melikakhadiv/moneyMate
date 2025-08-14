import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../transaction-entity.test-samples';

import { TransactionEntityFormService } from './transaction-entity-form.service';

describe('TransactionEntity Form Service', () => {
  let service: TransactionEntityFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TransactionEntityFormService);
  });

  describe('Service methods', () => {
    describe('createTransactionEntityFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createTransactionEntityFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            amount: expect.any(Object),
            date: expect.any(Object),
            description: expect.any(Object),
            type: expect.any(Object),
            account: expect.any(Object),
            category: expect.any(Object),
          }),
        );
      });

      it('passing ITransactionEntity should create a new form with FormGroup', () => {
        const formGroup = service.createTransactionEntityFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            amount: expect.any(Object),
            date: expect.any(Object),
            description: expect.any(Object),
            type: expect.any(Object),
            account: expect.any(Object),
            category: expect.any(Object),
          }),
        );
      });
    });

    describe('getTransactionEntity', () => {
      it('should return NewTransactionEntity for default TransactionEntity initial value', () => {
        const formGroup = service.createTransactionEntityFormGroup(sampleWithNewData);

        const transactionEntity = service.getTransactionEntity(formGroup) as any;

        expect(transactionEntity).toMatchObject(sampleWithNewData);
      });

      it('should return NewTransactionEntity for empty TransactionEntity initial value', () => {
        const formGroup = service.createTransactionEntityFormGroup();

        const transactionEntity = service.getTransactionEntity(formGroup) as any;

        expect(transactionEntity).toMatchObject({});
      });

      it('should return ITransactionEntity', () => {
        const formGroup = service.createTransactionEntityFormGroup(sampleWithRequiredData);

        const transactionEntity = service.getTransactionEntity(formGroup) as any;

        expect(transactionEntity).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ITransactionEntity should not enable id FormControl', () => {
        const formGroup = service.createTransactionEntityFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewTransactionEntity should disable id FormControl', () => {
        const formGroup = service.createTransactionEntityFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
