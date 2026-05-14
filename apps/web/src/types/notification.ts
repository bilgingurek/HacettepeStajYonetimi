export interface StudentNotification {
  id: number;
  dispatchGroupId: string;
  recipientUserId: number;
  recipientUserEmail: string;
  recipientUserDisplayName: string;
  creatorUserId: number;
  creatorUserEmail: string;
  creatorUserDisplayName: string;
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
  recipientUserIds?: number[];
  sendToAll?: boolean;
  title: string;
  message: string;
}

export interface UpdateStudentNotificationRequest {
  title: string;
  message: string;
}
