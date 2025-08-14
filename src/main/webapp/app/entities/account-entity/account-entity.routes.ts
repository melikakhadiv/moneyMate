import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import AccountEntityResolve from './route/account-entity-routing-resolve.service';

const accountEntityRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/account-entity.component').then(m => m.AccountEntityComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/account-entity-detail.component').then(m => m.AccountEntityDetailComponent),
    resolve: {
      accountEntity: AccountEntityResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/account-entity-update.component').then(m => m.AccountEntityUpdateComponent),
    resolve: {
      accountEntity: AccountEntityResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/account-entity-update.component').then(m => m.AccountEntityUpdateComponent),
    resolve: {
      accountEntity: AccountEntityResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default accountEntityRoute;
