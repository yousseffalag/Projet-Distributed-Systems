import { HttpErrorResponse } from '@angular/common/http';

export function apiErrorMessage(error: unknown, fallback: string): string {
  if (!(error instanceof HttpErrorResponse)) {
    return fallback;
  }
  if (error.status === 0) {
    return 'Le serveur E-Bank est injoignable. Vérifiez que Docker Compose est démarré.';
  }
  if (error.status === 401) {
    return 'Votre session a expiré. Reconnectez-vous pour continuer.';
  }
  if (error.status === 403) {
    return 'Votre compte ne possède pas les droits nécessaires pour cette action.';
  }
  return `${fallback} (HTTP ${error.status}).`;
}
