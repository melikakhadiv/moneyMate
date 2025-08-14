import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { ITransactionEntity } from '../transaction-entity.model';
import { TransactionEntityService } from '../service/transaction-entity.service';

@Component({
  templateUrl: './transaction-entity-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class TransactionEntityDeleteDialogComponent {
  transactionEntity?: ITransactionEntity;

  protected transactionEntityService = inject(TransactionEntityService);
  protected activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.transactionEntityService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
