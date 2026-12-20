import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';
import { AuthService } from './core/auth.service';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: {
            hasRole: () => true,
            isAdvisor: () => false,
            username: 'client-demo',
            initials: 'CL',
            logout: () => Promise.resolve(),
          },
        },
      ],
    }).compileComponents();
  });

  it('renders the secure E-Bank shell', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.brand strong')?.textContent).toContain('E-Bank');
    expect(compiled.querySelector('.main-nav a')?.textContent).toContain('Tableau de bord');
  });
});
