import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ITransactionEntity, NewTransactionEntity } from '../transaction-entity.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ITransactionEntity for edit and NewTransactionEntityFormGroupInput for create.
 */
type TransactionEntityFormGroupInput = ITransactionEntity | PartialWithRequiredKeyOf<NewTransactionEntity>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ITransactionEntity | NewTransactionEntity> = Omit<T, 'date'> & {
  date?: string | null;
};

type TransactionEntityFormRawValue = FormValueOf<ITransactionEntity>;

type NewTransactionEntityFormRawValue = FormValueOf<NewTransactionEntity>;

type TransactionEntityFormDefaults = Pick<NewTransactionEntity, 'id' | 'date'>;

type TransactionEntityFormGroupContent = {
  id: FormControl<TransactionEntityFormRawValue['id'] | NewTransactionEntity['id']>;
  amount: FormControl<TransactionEntityFormRawValue['amount']>;
  date: FormControl<TransactionEntityFormRawValue['date']>;
  description: FormControl<TransactionEntityFormRawValue['description']>;
  type: FormControl<TransactionEntityFormRawValue['type']>;
  account: FormControl<TransactionEntityFormRawValue['account']>;
  category: FormControl<TransactionEntityFormRawValue['category']>;
};

export type TransactionEntityFormGroup = FormGroup<TransactionEntityFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class TransactionEntityFormService {
  createTransactionEntityFormGroup(transactionEntity: TransactionEntityFormGroupInput = { id: null }): TransactionEntityFormGroup {
    const transactionEntityRawValue = this.convertTransactionEntityToTransactionEntityRawValue({
      ...this.getFormDefaults(),
      ...transactionEntity,
    });
    return new FormGroup<TransactionEntityFormGroupContent>({
      id: new FormControl(
        { value: transactionEntityRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      amount: new FormControl(transactionEntityRawValue.amount, {
        validators: [Validators.required],
      }),
      date: new FormControl(transactionEntityRawValue.date, {
        validators: [Validators.required],
      }),
      description: new FormControl(transactionEntityRawValue.description),
      type: new FormControl(transactionEntityRawValue.type, {
        validators: [Validators.required],
      }),
      account: new FormControl(transactionEntityRawValue.account),
      category: new FormControl(transactionEntityRawValue.category),
    });
  }

  getTransactionEntity(form: TransactionEntityFormGroup): ITransactionEntity | NewTransactionEntity {
    return this.convertTransactionEntityRawValueToTransactionEntity(
      form.getRawValue() as TransactionEntityFormRawValue | NewTransactionEntityFormRawValue,
    );
  }

  resetForm(form: TransactionEntityFormGroup, transactionEntity: TransactionEntityFormGroupInput): void {
    const transactionEntityRawValue = this.convertTransactionEntityToTransactionEntityRawValue({
      ...this.getFormDefaults(),
      ...transactionEntity,
    });
    form.reset(
      {
        ...transactionEntityRawValue,
        id: { value: transactionEntityRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): TransactionEntityFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      date: currentTime,
    };
  }

  private convertTransactionEntityRawValueToTransactionEntity(
    rawTransactionEntity: TransactionEntityFormRawValue | NewTransactionEntityFormRawValue,
  ): ITransactionEntity | NewTransactionEntity {
    return {
      ...rawTransactionEntity,
      date: dayjs(rawTransactionEntity.date, DATE_TIME_FORMAT),
    };
  }

  private convertTransactionEntityToTransactionEntityRawValue(
    transactionEntity: ITransactionEntity | (Partial<NewTransactionEntity> & TransactionEntityFormDefaults),
  ): TransactionEntityFormRawValue | PartialWithRequiredKeyOf<NewTransactionEntityFormRawValue> {
    return {
      ...transactionEntity,
      date: transactionEntity.date ? transactionEntity.date.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
