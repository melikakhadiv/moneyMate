import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IAccountEntity } from '../account-entity.model';
import { AccountEntityService } from '../service/account-entity.service';

const accountEntityResolve = (route: ActivatedRouteSnapshot): Observable<null | IAccountEntity> => {
  const id = route.params.id;
  if (id) {
    return inject(AccountEntityService)
      .find(id)
      .pipe(
        mergeMap((accountEntity: HttpResponse<IAccountEntity>) => {
          if (accountEntity.body) {
            return of(accountEntity.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default accountEntityResolve;
