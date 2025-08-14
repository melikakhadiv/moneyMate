import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { ICategoryEntity } from '../category-entity.model';

@Component({
  selector: 'jhi-category-entity-detail',
  templateUrl: './category-entity-detail.component.html',
  imports: [SharedModule, RouterModule],
})
export class CategoryEntityDetailComponent {
  categoryEntity = input<ICategoryEntity | null>(null);

  previousState(): void {
    window.history.back();
  }
}
