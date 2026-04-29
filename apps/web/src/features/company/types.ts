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
