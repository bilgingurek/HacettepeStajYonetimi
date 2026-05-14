export type FilterTab = 'All' | 'Active' | 'Expired';
export type StatusType = 'Active' | 'Expired';
export type InternshipIconType = 'code' | 'chart' | 'design';

export interface Announcement {
  id: number;
  title: string;
  department: string;
  company: string;
  companyInitials: string;
  companyColor: string;
  status: StatusType;
  deadline: string;
  icon: InternshipIconType;
  content?: string;
  rawDeadline?: string;
}

export interface ApiAnnouncement {
  id: number;
  title: string;
  companyName: string;
  applicationDeadline: string;
  isActive: boolean;
  content?: string;
}
