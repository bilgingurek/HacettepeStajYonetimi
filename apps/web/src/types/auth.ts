export type RoleName =
  | 'ADMIN'
  | 'STUDENT'
  | 'COORDINATOR'
  | 'SUPERVISOR'
  | 'TEACHING_ASSISTANT';

export interface AuthResponse {
  userId: number;
  email: string;
  displayName: string;
  roles: RoleName[];
  token: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface AuthUser {
  userId: number;
  email: string;
  displayName: string;
  roles: RoleName[];
}

export interface SetPasswordRequest {
  token: string;
  password: string;
}

export interface InitiateLoginRequest {
  email: string;
}

export interface SupervisorOTPRequest {
  email: string;
}

export interface SupervisorLoginRequest {
  email: string;
  verificationCode: string;
}
