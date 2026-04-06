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
