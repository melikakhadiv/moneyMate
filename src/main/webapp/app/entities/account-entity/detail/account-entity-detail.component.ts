import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { IAccountEntity } from '../account-entity.model';

@Component({
  selector: 'jhi-account-entity-detail',
  templateUrl: './account-entity-detail.component.html',
  imports: [SharedModule, RouterModule],
})
export class AccountEntityDetailComponent {
  accountEntity = input<IAccountEntity | null>(null);

  previousState(): void {
    window.history.back();
  }
}
