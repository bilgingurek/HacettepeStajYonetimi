export interface StudentNotification {
  id: number;
  recipientUserId: number;
  recipientUserEmail: string;
  creatorUserId: number;
  creatorUserEmail: string;
  title: string;
  message: string;
  read: boolean;
  readAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface NotificationRecipient {
  userId: number;
  email: string;
  displayName: string;
}

export interface CreateStudentNotificationRequest {
  recipientUserId: number;
  title: string;
  message: string;
}
