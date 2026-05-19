import { API_BASE_URL } from "./api";
import type {
  CreateStudentNotificationRequest,
  NotificationRecipient,
  StudentNotification,
  UpdateStudentNotificationRequest,
} from "../types/notification";

export async function listMyNotifications(
  token: string,
): Promise<StudentNotification[]> {
  const res = await fetch(`${API_BASE_URL}/api/notifications/me`, {
    headers: { Authorization: `Bearer ${token}` },
  });

  if (!res.ok) {
    throw new Error("notificationsFetchFailed");
  }

  return res.json();
}

export async function listStudentNotificationRecipients(
  token: string,
): Promise<NotificationRecipient[]> {
  const res = await fetch(`${API_BASE_URL}/api/notifications/recipients/students`, {
    headers: { Authorization: `Bearer ${token}` },
  });

  if (!res.ok) {
    throw new Error("notificationRecipientsFetchFailed");
  }

  return res.json();
}

export async function createStudentNotification(
  token: string,
  payload: CreateStudentNotificationRequest,
): Promise<StudentNotification[]> {
  const res = await fetch(`${API_BASE_URL}/api/notifications`, {
    method: "POST",
    headers: {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify(payload),
  });

  if (!res.ok) {
    throw new Error("notificationCreateFailed");
  }

  return res.json();
}

export async function listCreatedNotifications(
  token: string,
): Promise<StudentNotification[]> {
  const res = await fetch(`${API_BASE_URL}/api/notifications/created`, {
    headers: { Authorization: `Bearer ${token}` },
  });

  if (!res.ok) {
    throw new Error("createdNotificationsFetchFailed");
  }

  return res.json();
}

export async function updateNotificationDispatch(
  token: string,
  dispatchGroupId: string,
  payload: UpdateStudentNotificationRequest,
): Promise<StudentNotification[]> {
  const res = await fetch(
    `${API_BASE_URL}/api/notifications/dispatch/${dispatchGroupId}`,
    {
      method: "PUT",
      headers: {
        Authorization: `Bearer ${token}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify(payload),
    },
  );

  if (!res.ok) {
    throw new Error("notificationUpdateFailed");
  }

  return res.json();
}

export async function deleteNotificationDispatch(
  token: string,
  dispatchGroupId: string,
): Promise<void> {
  const res = await fetch(
    `${API_BASE_URL}/api/notifications/dispatch/${dispatchGroupId}`,
    {
      method: "DELETE",
      headers: { Authorization: `Bearer ${token}` },
    },
  );

  if (!res.ok) {
    throw new Error("notificationDeleteFailed");
  }
}

export async function deleteMyNotification(
  token: string,
  notificationId: number,
): Promise<void> {
  const res = await fetch(`${API_BASE_URL}/api/notifications/${notificationId}`, {
    method: "DELETE",
    headers: { Authorization: `Bearer ${token}` },
  });

  if (!res.ok) {
    throw new Error("notificationDeleteFailed");
  }
}

export async function markNotificationAsRead(
  token: string,
  notificationId: number,
): Promise<StudentNotification> {
  const res = await fetch(
    `${API_BASE_URL}/api/notifications/${notificationId}/read`,
    {
      method: "PATCH",
      headers: { Authorization: `Bearer ${token}` },
    },
  );

  if (!res.ok) {
    throw new Error("notificationMarkReadFailed");
  }

  return res.json();
}
