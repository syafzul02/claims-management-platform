import {
  Component,
  computed,
  EventEmitter,
  inject,
  Input,
  OnInit,
  Output,
  signal,
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { finalize, forkJoin, Observable } from 'rxjs';

import { ApiService } from '../../../core/services/api.service';

import { Claim, ClaimHistory, InformationRequest } from '../../../core/models/claim.model';

@Component({
  selector: 'app-claim-details',
  imports: [CommonModule, FormsModule],
  templateUrl: './claim-details.html',
  styleUrl: './claim-details.css',
})
export class ClaimDetails implements OnInit {
  @Input({ required: true })
  claimId!: string;

  @Output()
  closed = new EventEmitter<void>();

  @Output()
  updated = new EventEmitter<void>();

  readonly api = inject(ApiService);

  readonly claim = signal<Claim | null>(null);
  readonly history = signal<ClaimHistory[]>([]);
  readonly requests = signal<InformationRequest[]>([]);

  readonly loading = signal(false);
  readonly busy = signal(false);
  readonly error = signal('');
  readonly success = signal('');

  approvedAmount: number | null = null;

  rejectionReason = '';

  question = '';

  responses: Record<string, string> = {};

  readonly isStaff = computed(() => this.api.user()?.role === 'STAFF');

  // Only the assigned officer can process the claim.
  readonly isAssignedOfficer = computed(
    () => this.isStaff() && this.claim()?.assignedOfficerEmail === this.api.user()?.email,
  );

  ngOnInit(): void {
    this.load();
  }

  // Fetch the claim, its history and information requests.
  load(): void {
    this.loading.set(true);

    forkJoin({
      claim: this.api.getClaim(this.claimId),

      history: this.api.getClaimHistory(this.claimId),

      requests: this.api.getInformationRequests(this.claimId),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (result) => {
          this.claim.set(result.claim);

          this.history.set(result.history);

          this.requests.set(result.requests);

          this.approvedAmount = result.claim.approvedAmount ?? result.claim.claimedAmount;
        },

        error: () => {
          this.error.set('Unable to retrieve claim details.');
        },
      });
  }

  approve(): void {
    const claim = this.claim();
    const amount = this.approvedAmount;

    if (
      !claim ||
      amount === null ||
      !Number.isFinite(amount) ||
      amount <= 0 ||
      amount > claim.claimedAmount
    ) {
      this.error.set('Please enter a valid approved amount.');
      return;
    }

    this.execute(this.api.approveClaim(this.claimId, amount), 'Claim approved successfully.');
  }

  reject(): void {
    if (!this.rejectionReason.trim()) {
      this.error.set('Please provide a rejection reason.');
      return;
    }

    this.execute(
      this.api.rejectClaim(this.claimId, this.rejectionReason.trim()),
      'Claim rejected successfully.',
    );
  }

  settle(): void {
    if (!window.confirm('Confirm recording the full approved settlement?')) {
      return;
    }

    this.execute(this.api.settleClaim(this.claimId), 'Settlement recorded successfully.');
  }

  requestInformation(): void {
    if (!this.question.trim()) {
      this.error.set('Please enter the information required.');
      return;
    }

    this.execute(
      this.api.requestInformation(this.claimId, this.question.trim()),
      'Information requested successfully.',
    );
  }

  respond(requestId: string): void {
    const response = this.responses[requestId]?.trim();

    if (!response) {
      this.error.set('Please enter your response.');
      return;
    }

    this.execute(
      this.api.respondToInformation(this.claimId, requestId, response),
      'Response submitted successfully.',
    );
  }

  // Shared API action handling and refresh.
  private execute(action: Observable<unknown>, message: string): void {
    this.error.set('');
    this.success.set('');
    this.busy.set(true);

    action.pipe(finalize(() => this.busy.set(false))).subscribe({
      next: () => {
        this.success.set(message);

        this.rejectionReason = '';
        this.question = '';
        this.responses = {};

        this.updated.emit();

        this.load();
      },

      error: (err) => {
        this.error.set(
          err.status === 409
            ? 'The claim status has changed. Please refresh.'
            : err.status === 403
              ? 'You are not authorised to perform this action.'
              : err.status === 400
                ? 'Please check your submitted information.'
                : 'Unable to complete the requested action.',
        );
      },
    });
  }

  formatStatus(status: string): string {
    return status.replaceAll('_', ' ');
  }
}
