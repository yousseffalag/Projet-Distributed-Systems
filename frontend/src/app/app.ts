import { Icon } from './ui';
import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  imports: [Icon, RouterLink, RouterLinkActive, RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  readonly match = {
    paths: 'exact',
    fragment: 'exact',
    queryParams: 'ignored',
    matrixParams: 'ignored',
  } as const;
  readonly spaces = [
    {
      role: 'CLIENT',
      path: '/client',
      label: 'Mon espace',
      links: [
        { id: undefined, title: 'Tableau de bord', icon: 'grid' },
        { id: 'demandes', title: 'Mes demandes', icon: 'file' },
        { id: 'nouvelle', title: 'Nouvelle demande', icon: 'add' },
        { id: 'notifications', title: 'Notifications', icon: 'bell' },
        { id: 'telegram', title: 'Telegram', icon: 'plane' },
      ],
    },
    {
      role: 'ADVISOR',
      path: '/advisor',
      label: 'Conseiller',
      links: [
        { id: undefined, title: 'Tableau de bord', icon: 'grid' },
        { id: 'demandes', title: 'Dossiers clients', icon: 'file' },
        { id: 'attente', title: 'À traiter', icon: 'clock' },
      ],
    },
  ] as const;
  protected readonly auth = inject(AuthService);
}
