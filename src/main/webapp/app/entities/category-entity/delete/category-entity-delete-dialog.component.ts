import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { ICategoryEntity } from '../category-entity.model';
import { CategoryEntityService } from '../service/category-entity.service';

@Component({
  templateUrl: './category-entity-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class CategoryEntityDeleteDialogComponent {
  categoryEntity?: ICategoryEntity;

  protected categoryEntityService = inject(CategoryEntityService);
  protected activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.categoryEntityService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
