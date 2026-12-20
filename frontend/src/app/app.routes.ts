import { inject } from '@angular/core';
import { Routes } from '@angular/router';
import { AdvisorPage } from './pages/advisor-page';
import { ClientPage } from './pages/client-page';
import { ForbiddenPage } from './pages/forbidden-page';
import { roleGuard } from './core/auth.guard';
import { AuthService } from './core/auth.service';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    redirectTo: () => (inject(AuthService).isAdvisor() ? '/advisor' : '/client'),
  },
  {
    path: 'client',
    component: ClientPage,
    canActivate: [roleGuard('CLIENT')],
  },
  {
    path: 'advisor',
    component: AdvisorPage,
    canActivate: [roleGuard('ADVISOR')],
  },
  {
    path: 'forbidden',
    title: 'Accès refusé · E-Bank',
    component: ForbiddenPage,
  },
  { path: '**', redirectTo: '' },
];
