import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';
import { ClaimsPortal } from './features/claims/claims-portal';

import { ApiService } from './core/services/api.service';

@Component({
  selector: 'app-root',
  imports: [FormsModule, ClaimsPortal],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {

  readonly api = inject(ApiService);

  email = '';
  password = '';

  readonly loading = signal(false);
  readonly error = signal('');

  login(): void {

    this.error.set('');
    this.loading.set(true);

    this.api.login(this.email, this.password)
      .pipe(
        finalize(() => this.loading.set(false))
      )
      .subscribe({
        next: () => {
          this.password = '';
        },
        error: err => {
          this.error.set(
            err.status === 401
              ? 'Invalid email or password.'
              : 'Unable to connect to the server.'
          );
        }
      });
  }

  logout(): void {

    this.api.logout();
    this.email = '';
    this.password = '';
    this.error.set('');
  }
}