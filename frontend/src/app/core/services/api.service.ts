import { Injectable, inject, signal } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { tap } from 'rxjs';
import {
  Claim,
  CreateClaimRequest,
  DashboardSummary,
  InformationRequest,
  ClaimHistory,
} from '../models/claim.model';

export interface AuthUser {
  email: string;
  role: 'CLAIMANT' | 'STAFF';
}

@Injectable({
  providedIn: 'root',
})
export class ApiService {
  private readonly http = inject(HttpClient);

  // Keep authentication credentials in memory for the demo.
  private authorization = '';

  private readonly currentUser = signal<AuthUser | null>(null);

  readonly user = this.currentUser.asReadonly();

  // Select the claim endpoint according to the user's role.
  private claimPath(id: string): string {
    return this.user()?.role === 'STAFF' ? `/api/staff/claims/${id}` : `/api/claims/${id}`;
  }

  // Retrieve individual claim details.
  getClaim(id: string) {
    return this.http.get<Claim>(this.claimPath(id), { headers: this.getAuthHeaders() });
  }

  // Retrieve claim history.
  getClaimHistory(id: string) {
    return this.http.get<ClaimHistory[]>(`${this.claimPath(id)}/history`, {
      headers: this.getAuthHeaders(),
    });
  }

  // Retrieve additional information requests.
  getInformationRequests(id: string) {
    return this.http.get<InformationRequest[]>(`${this.claimPath(id)}/information-requests`, {
      headers: this.getAuthHeaders(),
    });
  }

  // Staff approval.
  approveClaim(id: string, approvedAmount: number) {
    return this.http.post<Claim>(
      `/api/staff/claims/${id}/approve`,
      { approvedAmount },
      { headers: this.getAuthHeaders() },
    );
  }

  // Staff rejection.
  rejectClaim(id: string, reason: string) {
    return this.http.post<Claim>(
      `/api/staff/claims/${id}/reject`,
      { reason },
      { headers: this.getAuthHeaders() },
    );
  }

  // Record settlement.
  settleClaim(id: string) {
    return this.http.post<Claim>(`/api/staff/claims/${id}/settle`, null, {
      headers: this.getAuthHeaders(),
    });
  }

  // Staff requests information.
  requestInformation(id: string, text: string) {
    return this.http.post<InformationRequest>(
      `/api/staff/claims/${id}/information-requests`,
      { text },
      { headers: this.getAuthHeaders() },
    );
  }

  // Claimant responds to an information request.
  respondToInformation(id: string, requestId: string, text: string) {
    return this.http.post<InformationRequest>(
      `/api/claims/${id}/information-requests/${requestId}/respond`,
      { text },
      { headers: this.getAuthHeaders() },
    );
  }
  // Authenticate the user through Spring Boot.
  login(email: string, password: string) {
    const bytes = new TextEncoder().encode(`${email}:${password}`);

    const credentials = btoa(Array.from(bytes, (byte) => String.fromCharCode(byte)).join(''));

    const authorization = `Basic ${credentials}`;

    const headers = new HttpHeaders({
      Authorization: authorization,
      'X-Requested-With': 'XMLHttpRequest',
    });

    return this.http.get<AuthUser>('/api/auth/me', { headers }).pipe(
      tap((user) => {
        this.authorization = authorization;
        this.currentUser.set(user);
      }),
    );
  }

  // Reusable headers for authenticated API requests.
  getAuthHeaders(): HttpHeaders {
    return new HttpHeaders({
      Authorization: this.authorization,
      'X-Requested-With': 'XMLHttpRequest',
    });
  }

  // Clear the frontend authentication state.
  logout(): void {
    this.authorization = '';
    this.currentUser.set(null);
  }

  // Submit a claim.
  createClaim(request: CreateClaimRequest) {
    return this.http.post<Claim>('/api/claims', request, { headers: this.getAuthHeaders() });
  }

  // Get claims according to the authenticated role.
  getClaims() {
    const endpoint = this.user()?.role === 'STAFF' ? '/api/staff/claims' : '/api/claims/my';

    return this.http.get<Claim[]>(endpoint, { headers: this.getAuthHeaders() });
  }

  // Pick up an incoming claim.
  assignClaim(id: string) {
    return this.http.post<Claim>(`/api/staff/claims/${id}/assign`, null, {
      headers: this.getAuthHeaders(),
    });
  }

  // Get staff dashboard metrics.
  getDashboardSummary() {
    return this.http.get<DashboardSummary>('/api/staff/dashboard/summary', {
      headers: this.getAuthHeaders(),
    });
  }
}
