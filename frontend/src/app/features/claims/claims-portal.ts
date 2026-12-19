import { Component, computed, inject, OnInit, signal } from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';

import { ApiService } from '../../core/services/api.service';
import { ClaimDetails } from './claim-details/claim-details';
import {
  Claim,
  ClaimType,
  DashboardSummary,
  CreateClaimRequest,
} from '../../core/models/claim.model';

@Component({
  selector: 'app-claims-portal',
  imports: [CommonModule, FormsModule, ClaimDetails],
  templateUrl: './claims-portal.html',
  styleUrl: './claims-portal.css',
})
export class ClaimsPortal implements OnInit {
  readonly api = inject(ApiService);

  readonly isStaff = computed(() => this.api.user()?.role === 'STAFF');

  readonly claims = signal<Claim[]>([]);
  readonly summary = signal<DashboardSummary | null>(null);

  readonly loading = signal(false);
  readonly submitting = signal(false);
  readonly assigningId = signal<string | null>(null);

  readonly error = signal('');
  readonly success = signal('');
  readonly showForm = signal(false);
  readonly statusFilter = signal('ALL');
  readonly selectedClaimId = signal<string | null>(null);

  readonly filteredClaims = computed(() => {
    const status = this.statusFilter();

    return status === 'ALL'
      ? this.claims()
      : this.claims().filter((claim) => claim.status === status);
  });

  readonly liabilities = computed(() =>
    Object.entries(this.summary()?.outstandingLiabilityByCurrency ?? {}),
  );

  readonly officerWorkload = computed(() =>
    Object.entries(this.summary()?.activeClaimsByOfficer ?? {}),
  );

  readonly maxDate = new Date().toISOString().slice(0, 10);

  form: CreateClaimRequest = this.newForm();

  ngOnInit(): void {
    this.refresh();
  }

  private newForm(): CreateClaimRequest {
    return {
      type: 'MOTOR' as ClaimType,
      incidentDate: '',
      description: '',
      market: 'MY',
      currency: 'MYR',
      claimedAmount: 0,
    };
  }

  // Refresh claims and dashboard metrics.
  refresh(): void {
    this.error.set('');
    this.loading.set(true);

    this.api
      .getClaims()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (claims) => this.claims.set(claims),
        error: () => {
          this.error.set('Unable to retrieve claims.');
        },
      });

    if (this.isStaff()) {
      this.api.getDashboardSummary().subscribe({
        next: (summary) => this.summary.set(summary),
        error: () => {
          this.error.set('Unable to retrieve dashboard metrics.');
        },
      });
    }
  }

  // Handle claimant form submission.
  submitClaim(): void {
    this.error.set('');
    this.success.set('');
    this.submitting.set(true);

    this.api
      .createClaim(this.form)
      .pipe(finalize(() => this.submitting.set(false)))
      .subscribe({
        next: () => {
          this.success.set('Claim submitted successfully.');

          this.form = this.newForm();

          this.showForm.set(false);

          this.refresh();
        },

        error: () => {
          this.error.set('Unable to submit claim. Please check the information.');
        },
      });
  }

  // Staff picks up a claim.
  assignClaim(id: string): void {
    this.error.set('');
    this.success.set('');
    this.assigningId.set(id);

    this.api
      .assignClaim(id)
      .pipe(finalize(() => this.assigningId.set(null)))
      .subscribe({
        next: () => {
          this.success.set('Claim assigned successfully.');

          this.refresh();
        },

        error: (err) => {
          this.error.set(
            err.status === 409
              ? 'This claim has already been assigned.'
              : 'Unable to assign claim.',
          );
        },
      });
  }

  formatStatus(status: string): string {
    return status.replaceAll('_', ' ');
  }
}
