import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../category-entity.test-samples';

import { CategoryEntityFormService } from './category-entity-form.service';

describe('CategoryEntity Form Service', () => {
  let service: CategoryEntityFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(CategoryEntityFormService);
  });

  describe('Service methods', () => {
    describe('createCategoryEntityFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createCategoryEntityFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            transactionType: expect.any(Object),
          }),
        );
      });

      it('passing ICategoryEntity should create a new form with FormGroup', () => {
        const formGroup = service.createCategoryEntityFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            transactionType: expect.any(Object),
          }),
        );
      });
    });

    describe('getCategoryEntity', () => {
      it('should return NewCategoryEntity for default CategoryEntity initial value', () => {
        const formGroup = service.createCategoryEntityFormGroup(sampleWithNewData);

        const categoryEntity = service.getCategoryEntity(formGroup) as any;

        expect(categoryEntity).toMatchObject(sampleWithNewData);
      });

      it('should return NewCategoryEntity for empty CategoryEntity initial value', () => {
        const formGroup = service.createCategoryEntityFormGroup();

        const categoryEntity = service.getCategoryEntity(formGroup) as any;

        expect(categoryEntity).toMatchObject({});
      });

      it('should return ICategoryEntity', () => {
        const formGroup = service.createCategoryEntityFormGroup(sampleWithRequiredData);

        const categoryEntity = service.getCategoryEntity(formGroup) as any;

        expect(categoryEntity).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ICategoryEntity should not enable id FormControl', () => {
        const formGroup = service.createCategoryEntityFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewCategoryEntity should disable id FormControl', () => {
        const formGroup = service.createCategoryEntityFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
