import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-forbidden-page',
  imports: [RouterLink],
  template: `
    <section class="forbidden">
      <span aria-hidden="true">403</span>
      <p class="eyebrow">ACCÈS RESTREINT</p>
      <h1>Cette page n’est pas accessible avec votre profil.</h1>
      <p>Les droits de votre compte ne permettent pas d’ouvrir cet espace.</p>
      <a routerLink="/">Retour à mon espace</a>
    </section>
  `,
  styles: `
    .forbidden { max-width: 560px; margin: 12vh auto; padding: 36px; text-align: center; }
    .forbidden > span { color: #dce2f2; font-size: 5rem; font-weight: 850; letter-spacing: -.08em; }
    .eyebrow { color: #7884a0; font-size: .68rem; font-weight: 800; letter-spacing: .13em; }
    h1 { color: #17213d; font-size: 1.7rem; line-height: 1.25; }
    p:not(.eyebrow) { color: #7884a0; line-height: 1.6; }
    a { display: inline-flex; margin-top: 14px; padding: 12px 16px; border-radius: 9px; background: #344ca9; color: #fff; font-weight: 750; text-decoration: none; }
  `,
})
export class ForbiddenPage {}
