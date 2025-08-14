import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ITransactionEntity } from '../transaction-entity.model';
import { TransactionEntityService } from '../service/transaction-entity.service';

const transactionEntityResolve = (route: ActivatedRouteSnapshot): Observable<null | ITransactionEntity> => {
  const id = route.params.id;
  if (id) {
    return inject(TransactionEntityService)
      .find(id)
      .pipe(
        mergeMap((transactionEntity: HttpResponse<ITransactionEntity>) => {
          if (transactionEntity.body) {
            return of(transactionEntity.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default transactionEntityResolve;
