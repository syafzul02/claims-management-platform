export type ClaimType = 'MOTOR' | 'PROPERTY';

export type ClaimStatus =
  'SUBMITTED' | 'UNDER_REVIEW' | 'AWAITING_INFORMATION' | 'APPROVED' | 'REJECTED' | 'SETTLED';

export interface Claim {
  id: string;
  claimNumber: string;
  claimantEmail: string;
  assignedOfficerEmail: string | null;

  type: ClaimType;
  status: ClaimStatus;

  incidentDate: string;
  description: string;
  market: string;
  currency: string;

  claimedAmount: number;
  estimatedLiability: number;
  approvedAmount: number | null;
  settledAmount: number | null;
  rejectionReason: string | null;

  createdAt: string;
  updatedAt: string;
}

export interface CreateClaimRequest {
  type: ClaimType;
  incidentDate: string;
  description: string;
  market: string;
  currency: string;
  claimedAmount: number;
}

export interface DashboardSummary {
  totalClaims: number;
  outstandingClaims: number;
  unassignedClaims: number;
  settledThisMonth: number;

  statusCounts: Record<ClaimStatus, number>;

  outstandingLiabilityByCurrency: Record<string, number>;

  activeClaimsByOfficer: Record<string, number>;

  settledThisMonthByOfficer: Record<string, number>;
}

export interface InformationRequest {
  id: string;
  question: string;
  response: string | null;
  createdAt: string;
  respondedAt: string | null;
}

export interface ClaimHistory {
  id: string;
  previousStatus: ClaimStatus | null;
  newStatus: ClaimStatus;
  changedBy: string;
  changedAt: string;
}
