import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { ITransactionEntity } from '../transaction-entity.model';

@Component({
  selector: 'jhi-transaction-entity-detail',
  templateUrl: './transaction-entity-detail.component.html',
  imports: [SharedModule, RouterModule, FormatMediumDatetimePipe],
})
export class TransactionEntityDetailComponent {
  transactionEntity = input<ITransactionEntity | null>(null);

  previousState(): void {
    window.history.back();
  }
}
