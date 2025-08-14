import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import TransactionEntityResolve from './route/transaction-entity-routing-resolve.service';

const transactionEntityRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/transaction-entity.component').then(m => m.TransactionEntityComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/transaction-entity-detail.component').then(m => m.TransactionEntityDetailComponent),
    resolve: {
      transactionEntity: TransactionEntityResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/transaction-entity-update.component').then(m => m.TransactionEntityUpdateComponent),
    resolve: {
      transactionEntity: TransactionEntityResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/transaction-entity-update.component').then(m => m.TransactionEntityUpdateComponent),
    resolve: {
      transactionEntity: TransactionEntityResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default transactionEntityRoute;
