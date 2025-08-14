import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { TransactionType } from 'app/entities/enumerations/transaction-type.model';
import { ICategoryEntity } from '../category-entity.model';
import { CategoryEntityService } from '../service/category-entity.service';
import { CategoryEntityFormGroup, CategoryEntityFormService } from './category-entity-form.service';

@Component({
  selector: 'jhi-category-entity-update',
  templateUrl: './category-entity-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class CategoryEntityUpdateComponent implements OnInit {
  isSaving = false;
  categoryEntity: ICategoryEntity | null = null;
  transactionTypeValues = Object.keys(TransactionType);

  protected categoryEntityService = inject(CategoryEntityService);
  protected categoryEntityFormService = inject(CategoryEntityFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: CategoryEntityFormGroup = this.categoryEntityFormService.createCategoryEntityFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ categoryEntity }) => {
      this.categoryEntity = categoryEntity;
      if (categoryEntity) {
        this.updateForm(categoryEntity);
      }
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const categoryEntity = this.categoryEntityFormService.getCategoryEntity(this.editForm);
    if (categoryEntity.id !== null) {
      this.subscribeToSaveResponse(this.categoryEntityService.update(categoryEntity));
    } else {
      this.subscribeToSaveResponse(this.categoryEntityService.create(categoryEntity));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ICategoryEntity>>): void {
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

  protected updateForm(categoryEntity: ICategoryEntity): void {
    this.categoryEntity = categoryEntity;
    this.categoryEntityFormService.resetForm(this.editForm, categoryEntity);
  }
}
