import { Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'authority',
    data: { pageTitle: 'moneyMateApp.adminAuthority.home.title' },
    loadChildren: () => import('./admin/authority/authority.routes'),
  },
  {
    path: 'account-entity',
    data: { pageTitle: 'moneyMateApp.accountEntity.home.title' },
    loadChildren: () => import('./account-entity/account-entity.routes'),
  },
  {
    path: 'category-entity',
    data: { pageTitle: 'moneyMateApp.categoryEntity.home.title' },
    loadChildren: () => import('./category-entity/category-entity.routes'),
  },
  {
    path: 'transaction-entity',
    data: { pageTitle: 'moneyMateApp.transactionEntity.home.title' },
    loadChildren: () => import('./transaction-entity/transaction-entity.routes'),
  },
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
