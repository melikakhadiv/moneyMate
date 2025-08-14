import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ICategoryEntity } from '../category-entity.model';
import { CategoryEntityService } from '../service/category-entity.service';

const categoryEntityResolve = (route: ActivatedRouteSnapshot): Observable<null | ICategoryEntity> => {
  const id = route.params.id;
  if (id) {
    return inject(CategoryEntityService)
      .find(id)
      .pipe(
        mergeMap((categoryEntity: HttpResponse<ICategoryEntity>) => {
          if (categoryEntity.body) {
            return of(categoryEntity.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default categoryEntityResolve;
