import { API_BASE_URL } from "../constants/app";
import type { CreateReservationRequest, Reservation } from "../types";
import { getAuthHeaders } from "../state/auth";

export async function createReservation(
  request: CreateReservationRequest
): Promise<Reservation> {
  const response = await fetch(`${API_BASE_URL}/reservations`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Accept: "application/json",
      ...getAuthHeaders(),
    },
    body: JSON.stringify(request),
  });

  if (!response.ok) {
    if (response.status === 409) {
      throw new Error("该时段座位已被预约，请选择其他时段");
    }
    throw new Error(`预约失败: ${response.status}`);
  }

  return response.json() as Promise<Reservation>;
}

export async function getMyReservations(): Promise<Reservation[]> {
  const response = await fetch(`${API_BASE_URL}/reservations/my`, {
    headers: {
      Accept: "application/json",
      ...getAuthHeaders(),
    },
  });

  if (!response.ok) {
    throw new Error(`获取预约列表失败: ${response.status}`);
  }

  return response.json() as Promise<Reservation[]>;
}

export async function cancelReservation(id: number): Promise<Reservation> {
  const response = await fetch(`${API_BASE_URL}/reservations/${id}/cancel`, {
    method: "PUT",
    headers: {
      Accept: "application/json",
      ...getAuthHeaders(),
    },
  });

  if (!response.ok) {
    throw new Error(`取消预约失败: ${response.status}`);
  }

  return response.json() as Promise<Reservation>;
}

export async function checkIn(id: number): Promise<Reservation> {
  const response = await fetch(`${API_BASE_URL}/reservations/${id}/checkin`, {
    method: "PUT",
    headers: {
      Accept: "application/json",
      ...getAuthHeaders(),
    },
  });

  if (!response.ok) {
    throw new Error(`签到失败: ${response.status}`);
  }

  return response.json() as Promise<Reservation>;
}

export async function checkOut(id: number): Promise<Reservation> {
  const response = await fetch(`${API_BASE_URL}/reservations/${id}/checkout`, {
    method: "PUT",
    headers: {
      Accept: "application/json",
      ...getAuthHeaders(),
    },
  });

  if (!response.ok) {
    throw new Error(`签退失败: ${response.status}`);
  }

  return response.json() as Promise<Reservation>;
}
