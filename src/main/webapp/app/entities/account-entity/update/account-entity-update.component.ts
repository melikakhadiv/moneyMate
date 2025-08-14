import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { AccountType } from 'app/entities/enumerations/account-type.model';
import { IAccountEntity } from '../account-entity.model';
import { AccountEntityService } from '../service/account-entity.service';
import { AccountEntityFormGroup, AccountEntityFormService } from './account-entity-form.service';

@Component({
  selector: 'jhi-account-entity-update',
  templateUrl: './account-entity-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class AccountEntityUpdateComponent implements OnInit {
  isSaving = false;
  accountEntity: IAccountEntity | null = null;
  accountTypeValues = Object.keys(AccountType);

  protected accountEntityService = inject(AccountEntityService);
  protected accountEntityFormService = inject(AccountEntityFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: AccountEntityFormGroup = this.accountEntityFormService.createAccountEntityFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ accountEntity }) => {
      this.accountEntity = accountEntity;
      if (accountEntity) {
        this.updateForm(accountEntity);
      }
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const accountEntity = this.accountEntityFormService.getAccountEntity(this.editForm);
    if (accountEntity.id !== null) {
      this.subscribeToSaveResponse(this.accountEntityService.update(accountEntity));
    } else {
      this.subscribeToSaveResponse(this.accountEntityService.create(accountEntity));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IAccountEntity>>): void {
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

  protected updateForm(accountEntity: IAccountEntity): void {
    this.accountEntity = accountEntity;
    this.accountEntityFormService.resetForm(this.editForm, accountEntity);
  }
}
