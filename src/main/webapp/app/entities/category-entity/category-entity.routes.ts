import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import CategoryEntityResolve from './route/category-entity-routing-resolve.service';

const categoryEntityRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/category-entity.component').then(m => m.CategoryEntityComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/category-entity-detail.component').then(m => m.CategoryEntityDetailComponent),
    resolve: {
      categoryEntity: CategoryEntityResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/category-entity-update.component').then(m => m.CategoryEntityUpdateComponent),
    resolve: {
      categoryEntity: CategoryEntityResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/category-entity-update.component').then(m => m.CategoryEntityUpdateComponent),
    resolve: {
      categoryEntity: CategoryEntityResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default categoryEntityRoute;
