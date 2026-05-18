export interface CompanyDTO {
  id: number;
  name: string;
  sector: string | null;
  description: string | null;
  website: string | null;
  address: string | null;
  status: string;
  internshipCount: number;
}

export interface CompanyInternshipDTO {
  id: number;
  studentName: string;
  studentNumber: string;
  courseCode: string | null;
  status: string;
  startDate: string | null;
  endDate: string | null;
  workingDays: number | null;
}

export interface CreateCompanyRequest {
  name: string;
  sector?: string;
  description?: string;
  website?: string;
  address?: string;
}

export interface UpdateCompanyRequest {
  name?: string;
  sector?: string;
  description?: string;
  website?: string;
  address?: string;
}

export interface CompanySectorDTO {
  id: number;
  code: string;
  name: string;
  active: boolean;
}

export interface CreateCompanySectorRequest {
  name: string;
}

export interface UpdateCompanySectorRequest {
  name?: string;
  active?: boolean;
}
