import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { ICategoryEntity, NewCategoryEntity } from '../category-entity.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ICategoryEntity for edit and NewCategoryEntityFormGroupInput for create.
 */
type CategoryEntityFormGroupInput = ICategoryEntity | PartialWithRequiredKeyOf<NewCategoryEntity>;

type CategoryEntityFormDefaults = Pick<NewCategoryEntity, 'id'>;

type CategoryEntityFormGroupContent = {
  id: FormControl<ICategoryEntity['id'] | NewCategoryEntity['id']>;
  name: FormControl<ICategoryEntity['name']>;
  transactionType: FormControl<ICategoryEntity['transactionType']>;
};

export type CategoryEntityFormGroup = FormGroup<CategoryEntityFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class CategoryEntityFormService {
  createCategoryEntityFormGroup(categoryEntity: CategoryEntityFormGroupInput = { id: null }): CategoryEntityFormGroup {
    const categoryEntityRawValue = {
      ...this.getFormDefaults(),
      ...categoryEntity,
    };
    return new FormGroup<CategoryEntityFormGroupContent>({
      id: new FormControl(
        { value: categoryEntityRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      name: new FormControl(categoryEntityRawValue.name, {
        validators: [Validators.required],
      }),
      transactionType: new FormControl(categoryEntityRawValue.transactionType, {
        validators: [Validators.required],
      }),
    });
  }

  getCategoryEntity(form: CategoryEntityFormGroup): ICategoryEntity | NewCategoryEntity {
    return form.getRawValue() as ICategoryEntity | NewCategoryEntity;
  }

  resetForm(form: CategoryEntityFormGroup, categoryEntity: CategoryEntityFormGroupInput): void {
    const categoryEntityRawValue = { ...this.getFormDefaults(), ...categoryEntity };
    form.reset(
      {
        ...categoryEntityRawValue,
        id: { value: categoryEntityRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): CategoryEntityFormDefaults {
    return {
      id: null,
    };
  }
}
