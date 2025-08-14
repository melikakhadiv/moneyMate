import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { IAccountEntity } from '../account-entity.model';
import { AccountEntityService } from '../service/account-entity.service';

@Component({
  templateUrl: './account-entity-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class AccountEntityDeleteDialogComponent {
  accountEntity?: IAccountEntity;

  protected accountEntityService = inject(AccountEntityService);
  protected activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.accountEntityService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
