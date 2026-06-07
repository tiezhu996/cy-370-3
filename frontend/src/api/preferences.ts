import { API_BASE_URL } from "../constants/app";
import type { UserPreference } from "../types";
import { getAuthHeaders } from "../state/auth";

export async function getMyPreference(): Promise<UserPreference> {
  const response = await fetch(`${API_BASE_URL}/preferences/me`, {
    headers: {
      Accept: "application/json",
      ...getAuthHeaders(),
    },
  });

  if (!response.ok) {
    throw new Error(`获取偏好设置失败: ${response.status}`);
  }

  return response.json() as Promise<UserPreference>;
}

export async function recalculatePreference(): Promise<UserPreference> {
  const response = await fetch(`${API_BASE_URL}/preferences/recalculate`, {
    method: "POST",
    headers: {
      Accept: "application/json",
      ...getAuthHeaders(),
    },
  });

  if (!response.ok) {
    throw new Error(`重新计算偏好失败: ${response.status}`);
  }

  return response.json() as Promise<UserPreference>;
}

export async function updatePreference(data: {
  preferredFloor?: number;
  preferredSeatType?: string;
  preferredArea?: string;
  preferWindow?: boolean;
  preferPower?: boolean;
}): Promise<UserPreference> {
  const response = await fetch(`${API_BASE_URL}/preferences/me`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
      Accept: "application/json",
      ...getAuthHeaders(),
    },
    body: JSON.stringify(data),
  });

  if (!response.ok) {
    throw new Error(`更新偏好设置失败: ${response.status}`);
  }

  return response.json() as Promise<UserPreference>;
}
