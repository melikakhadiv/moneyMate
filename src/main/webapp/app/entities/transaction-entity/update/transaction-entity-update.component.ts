import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { IAccountEntity } from 'app/entities/account-entity/account-entity.model';
import { AccountEntityService } from 'app/entities/account-entity/service/account-entity.service';
import { ICategoryEntity } from 'app/entities/category-entity/category-entity.model';
import { CategoryEntityService } from 'app/entities/category-entity/service/category-entity.service';
import { TransactionType } from 'app/entities/enumerations/transaction-type.model';
import { TransactionEntityService } from '../service/transaction-entity.service';
import { ITransactionEntity } from '../transaction-entity.model';
import { TransactionEntityFormGroup, TransactionEntityFormService } from './transaction-entity-form.service';

@Component({
  selector: 'jhi-transaction-entity-update',
  templateUrl: './transaction-entity-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class TransactionEntityUpdateComponent implements OnInit {
  isSaving = false;
  transactionEntity: ITransactionEntity | null = null;
  transactionTypeValues = Object.keys(TransactionType);

  accountEntitiesSharedCollection: IAccountEntity[] = [];
  categoryEntitiesSharedCollection: ICategoryEntity[] = [];

  protected transactionEntityService = inject(TransactionEntityService);
  protected transactionEntityFormService = inject(TransactionEntityFormService);
  protected accountEntityService = inject(AccountEntityService);
  protected categoryEntityService = inject(CategoryEntityService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: TransactionEntityFormGroup = this.transactionEntityFormService.createTransactionEntityFormGroup();

  compareAccountEntity = (o1: IAccountEntity | null, o2: IAccountEntity | null): boolean =>
    this.accountEntityService.compareAccountEntity(o1, o2);

  compareCategoryEntity = (o1: ICategoryEntity | null, o2: ICategoryEntity | null): boolean =>
    this.categoryEntityService.compareCategoryEntity(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ transactionEntity }) => {
      this.transactionEntity = transactionEntity;
      if (transactionEntity) {
        this.updateForm(transactionEntity);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const transactionEntity = this.transactionEntityFormService.getTransactionEntity(this.editForm);
    if (transactionEntity.id !== null) {
      this.subscribeToSaveResponse(this.transactionEntityService.update(transactionEntity));
    } else {
      this.subscribeToSaveResponse(this.transactionEntityService.create(transactionEntity));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ITransactionEntity>>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving = false;
  }

  protected updateForm(transactionEntity: ITransactionEntity): void {
    this.transactionEntity = transactionEntity;
    this.transactionEntityFormService.resetForm(this.editForm, transactionEntity);

    this.accountEntitiesSharedCollection = this.accountEntityService.addAccountEntityToCollectionIfMissing<IAccountEntity>(
      this.accountEntitiesSharedCollection,
      transactionEntity.account,
    );
    this.categoryEntitiesSharedCollection = this.categoryEntityService.addCategoryEntityToCollectionIfMissing<ICategoryEntity>(
      this.categoryEntitiesSharedCollection,
      transactionEntity.category,
    );
  }

  protected loadRelationshipsOptions(): void {
    this.accountEntityService
      .query()
      .pipe(map((res: HttpResponse<IAccountEntity[]>) => res.body ?? []))
      .pipe(
        map((accountEntities: IAccountEntity[]) =>
          this.accountEntityService.addAccountEntityToCollectionIfMissing<IAccountEntity>(accountEntities, this.transactionEntity?.account),
        ),
      )
      .subscribe((accountEntities: IAccountEntity[]) => (this.accountEntitiesSharedCollection = accountEntities));

    this.categoryEntityService
      .query()
      .pipe(map((res: HttpResponse<ICategoryEntity[]>) => res.body ?? []))
      .pipe(
        map((categoryEntities: ICategoryEntity[]) =>
          this.categoryEntityService.addCategoryEntityToCollectionIfMissing<ICategoryEntity>(
            categoryEntities,
            this.transactionEntity?.category,
          ),
        ),
      )
      .subscribe((categoryEntities: ICategoryEntity[]) => (this.categoryEntitiesSharedCollection = categoryEntities));
  }
}
