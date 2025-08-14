import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { IAccountEntity } from 'app/entities/account-entity/account-entity.model';
import { AccountEntityService } from 'app/entities/account-entity/service/account-entity.service';
import { ICategoryEntity } from 'app/entities/category-entity/category-entity.model';
import { CategoryEntityService } from 'app/entities/category-entity/service/category-entity.service';
import { ITransactionEntity } from '../transaction-entity.model';
import { TransactionEntityService } from '../service/transaction-entity.service';
import { TransactionEntityFormService } from './transaction-entity-form.service';

import { TransactionEntityUpdateComponent } from './transaction-entity-update.component';

describe('TransactionEntity Management Update Component', () => {
  let comp: TransactionEntityUpdateComponent;
  let fixture: ComponentFixture<TransactionEntityUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let transactionEntityFormService: TransactionEntityFormService;
  let transactionEntityService: TransactionEntityService;
  let accountEntityService: AccountEntityService;
  let categoryEntityService: CategoryEntityService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TransactionEntityUpdateComponent],
      providers: [
        provideHttpClient(),
        FormBuilder,
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    })
      .overrideTemplate(TransactionEntityUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(TransactionEntityUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    transactionEntityFormService = TestBed.inject(TransactionEntityFormService);
    transactionEntityService = TestBed.inject(TransactionEntityService);
    accountEntityService = TestBed.inject(AccountEntityService);
    categoryEntityService = TestBed.inject(CategoryEntityService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call AccountEntity query and add missing value', () => {
      const transactionEntity: ITransactionEntity = { id: 20114 };
      const account: IAccountEntity = { id: 4508 };
      transactionEntity.account = account;

      const accountEntityCollection: IAccountEntity[] = [{ id: 4508 }];
      jest.spyOn(accountEntityService, 'query').mockReturnValue(of(new HttpResponse({ body: accountEntityCollection })));
      const additionalAccountEntities = [account];
      const expectedCollection: IAccountEntity[] = [...additionalAccountEntities, ...accountEntityCollection];
      jest.spyOn(accountEntityService, 'addAccountEntityToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ transactionEntity });
      comp.ngOnInit();

      expect(accountEntityService.query).toHaveBeenCalled();
      expect(accountEntityService.addAccountEntityToCollectionIfMissing).toHaveBeenCalledWith(
        accountEntityCollection,
        ...additionalAccountEntities.map(expect.objectContaining),
      );
      expect(comp.accountEntitiesSharedCollection).toEqual(expectedCollection);
    });

    it('should call CategoryEntity query and add missing value', () => {
      const transactionEntity: ITransactionEntity = { id: 20114 };
      const category: ICategoryEntity = { id: 24606 };
      transactionEntity.category = category;

      const categoryEntityCollection: ICategoryEntity[] = [{ id: 24606 }];
      jest.spyOn(categoryEntityService, 'query').mockReturnValue(of(new HttpResponse({ body: categoryEntityCollection })));
      const additionalCategoryEntities = [category];
      const expectedCollection: ICategoryEntity[] = [...additionalCategoryEntities, ...categoryEntityCollection];
      jest.spyOn(categoryEntityService, 'addCategoryEntityToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ transactionEntity });
      comp.ngOnInit();

      expect(categoryEntityService.query).toHaveBeenCalled();
      expect(categoryEntityService.addCategoryEntityToCollectionIfMissing).toHaveBeenCalledWith(
        categoryEntityCollection,
        ...additionalCategoryEntities.map(expect.objectContaining),
      );
      expect(comp.categoryEntitiesSharedCollection).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const transactionEntity: ITransactionEntity = { id: 20114 };
      const account: IAccountEntity = { id: 4508 };
      transactionEntity.account = account;
      const category: ICategoryEntity = { id: 24606 };
      transactionEntity.category = category;

      activatedRoute.data = of({ transactionEntity });
      comp.ngOnInit();

      expect(comp.accountEntitiesSharedCollection).toContainEqual(account);
      expect(comp.categoryEntitiesSharedCollection).toContainEqual(category);
      expect(comp.transactionEntity).toEqual(transactionEntity);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ITransactionEntity>>();
      const transactionEntity = { id: 7298 };
      jest.spyOn(transactionEntityFormService, 'getTransactionEntity').mockReturnValue(transactionEntity);
      jest.spyOn(transactionEntityService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ transactionEntity });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: transactionEntity }));
      saveSubject.complete();

      // THEN
      expect(transactionEntityFormService.getTransactionEntity).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(transactionEntityService.update).toHaveBeenCalledWith(expect.objectContaining(transactionEntity));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ITransactionEntity>>();
      const transactionEntity = { id: 7298 };
      jest.spyOn(transactionEntityFormService, 'getTransactionEntity').mockReturnValue({ id: null });
      jest.spyOn(transactionEntityService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ transactionEntity: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: transactionEntity }));
      saveSubject.complete();

      // THEN
      expect(transactionEntityFormService.getTransactionEntity).toHaveBeenCalled();
      expect(transactionEntityService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ITransactionEntity>>();
      const transactionEntity = { id: 7298 };
      jest.spyOn(transactionEntityService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ transactionEntity });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(transactionEntityService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareAccountEntity', () => {
      it('should forward to accountEntityService', () => {
        const entity = { id: 4508 };
        const entity2 = { id: 2852 };
        jest.spyOn(accountEntityService, 'compareAccountEntity');
        comp.compareAccountEntity(entity, entity2);
        expect(accountEntityService.compareAccountEntity).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareCategoryEntity', () => {
      it('should forward to categoryEntityService', () => {
        const entity = { id: 24606 };
        const entity2 = { id: 17885 };
        jest.spyOn(categoryEntityService, 'compareCategoryEntity');
        comp.compareCategoryEntity(entity, entity2);
        expect(categoryEntityService.compareCategoryEntity).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
