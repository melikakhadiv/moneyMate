import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IAccountEntity, NewAccountEntity } from '../account-entity.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IAccountEntity for edit and NewAccountEntityFormGroupInput for create.
 */
type AccountEntityFormGroupInput = IAccountEntity | PartialWithRequiredKeyOf<NewAccountEntity>;

type AccountEntityFormDefaults = Pick<NewAccountEntity, 'id'>;

type AccountEntityFormGroupContent = {
  id: FormControl<IAccountEntity['id'] | NewAccountEntity['id']>;
  name: FormControl<IAccountEntity['name']>;
  type: FormControl<IAccountEntity['type']>;
  balance: FormControl<IAccountEntity['balance']>;
};

export type AccountEntityFormGroup = FormGroup<AccountEntityFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class AccountEntityFormService {
  createAccountEntityFormGroup(accountEntity: AccountEntityFormGroupInput = { id: null }): AccountEntityFormGroup {
    const accountEntityRawValue = {
      ...this.getFormDefaults(),
      ...accountEntity,
    };
    return new FormGroup<AccountEntityFormGroupContent>({
      id: new FormControl(
        { value: accountEntityRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      name: new FormControl(accountEntityRawValue.name, {
        validators: [Validators.required],
      }),
      type: new FormControl(accountEntityRawValue.type, {
        validators: [Validators.required],
      }),
      balance: new FormControl(accountEntityRawValue.balance, {
        validators: [Validators.required],
      }),
    });
  }

  getAccountEntity(form: AccountEntityFormGroup): IAccountEntity | NewAccountEntity {
    return form.getRawValue() as IAccountEntity | NewAccountEntity;
  }

  resetForm(form: AccountEntityFormGroup, accountEntity: AccountEntityFormGroupInput): void {
    const accountEntityRawValue = { ...this.getFormDefaults(), ...accountEntity };
    form.reset(
      {
        ...accountEntityRawValue,
        id: { value: accountEntityRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): AccountEntityFormDefaults {
    return {
      id: null,
    };
  }
}
