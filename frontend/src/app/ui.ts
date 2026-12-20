import { Component, Directive, ElementRef, inject, input } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';
import { of } from 'rxjs';

export function currentSection() {
  return toSignal(inject(ActivatedRoute, { optional: true })?.fragment ?? of(null), {
    initialValue: null,
  });
}

@Directive({ selector: 'dialog[popup]' })
export class Popup {
  private element = inject(ElementRef<HTMLDialogElement>);
  ngAfterViewInit() {
    this.element.nativeElement.showModal?.();
  }
}

const paths = {
  grid: 'M3 3h7v7H3z M14 3h7v7h-7z M3 14h7v7H3z M14 14h7v7h-7z',
  file: 'M5 3h9l5 5v13H5z M14 3v6h5 M9 13h6 M9 17h4',
  add: 'M12 5v14 M5 12h14',
  bell: 'M4 17h16l-2-4V9a6 6 0 0 0-12 0v4z M10 20q2 3 4 0 M12 2v1',
  plane: 'M2 10 22 2l-5 20-6-6-4 3v-5L2 10z M7 14 17 7l-6 9',
  logout: 'M10 4H4v16h6 M9 12h12l-4-4 M21 12l-4 4',
  refresh: 'M20 10a8 8 0 0 0-14-4L3 9m0-5v5h5 M4 14a8 8 0 0 0 14 4l3-3m0 5v-5h-5',
  search: 'M17 10a7 7 0 1 1-14 0 7 7 0 1 1 14 0 M15 15l6 6',
  next: 'M9 6l6 6-6 6',
  calendar: 'M4 5h16v16H4z M4 10h16 M8 3v4 M16 3v4',
  clock: 'M21 12a9 9 0 1 1-18 0 9 9 0 1 1 18 0 M12 7v5l3 2',
  tick: 'M5 12l5 5L20 6',
  close: 'M6 6l12 12M6 18 18 6',
  eye: 'M2 12Q12 -3 22 12Q12 27 2 12 M15 12a3 3 0 1 1-6 0 3 3 0 1 1 6 0',
  hidden: 'M3 3l18 18 M9 5Q16 3 22 12l-3 4 M5 8l-3 4q6 9 14 6',
  history: 'M3 4v6h6 M3 10a9 9 0 1 1 1 7 M12 7v5l4 2',
  wallet: 'M20 8H5a2 2 0 0 1 0-4h12v4 M3 6v14h17V8 M21 12h-6v4h6z',
};
@Component({
  selector: 'ui-icon',
  template: `<svg
    aria-hidden="true"
    width="1em"
    height="1em"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    stroke-width="1.8"
    stroke-linecap="round"
    stroke-linejoin="round"
  >
    <path [attr.d]="paths[name()]" />
  </svg>`,
})
export class Icon {
  readonly paths = paths;
  name = input.required<keyof typeof paths>();
}
