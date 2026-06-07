import { API_BASE_URL } from "../constants/app";
import type { Seat } from "../types";
import { getAuthHeaders } from "../state/auth";

export async function getFloors(): Promise<number[]> {
  const response = await fetch(`${API_BASE_URL}/seats/floors`, {
    headers: {
      Accept: "application/json",
      ...getAuthHeaders(),
    },
  });

  if (!response.ok) {
    throw new Error(`获取楼层列表失败: ${response.status}`);
  }

  return response.json() as Promise<number[]>;
}

export async function getRecommendedFloor(): Promise<number> {
  const response = await fetch(`${API_BASE_URL}/seats/recommended-floor`, {
    headers: {
      Accept: "application/json",
      ...getAuthHeaders(),
    },
  });

  if (!response.ok) {
    throw new Error(`获取推荐楼层失败: ${response.status}`);
  }

  const data = await response.json();
  return data.floor;
}

export async function getAreas(floor: number): Promise<string[]> {
  const response = await fetch(`${API_BASE_URL}/seats/floors/${floor}/areas`, {
    headers: {
      Accept: "application/json",
      ...getAuthHeaders(),
    },
  });

  if (!response.ok) {
    throw new Error(`获取区域列表失败: ${response.status}`);
  }

  return response.json() as Promise<string[]>;
}

export async function getSeatsByFloor(
  floor: number,
  applyPreference: boolean = true
): Promise<Seat[]> {
  const url = `${API_BASE_URL}/seats/floors/${floor}?applyPreference=${applyPreference}`;
  const response = await fetch(url, {
    headers: {
      Accept: "application/json",
      ...getAuthHeaders(),
    },
  });

  if (!response.ok) {
    throw new Error(`获取座位列表失败: ${response.status}`);
  }

  return response.json() as Promise<Seat[]>;
}

export async function getSeatById(
  id: number,
  applyPreference: boolean = true
): Promise<Seat> {
  const url = `${API_BASE_URL}/seats/${id}?applyPreference=${applyPreference}`;
  const response = await fetch(url, {
    headers: {
      Accept: "application/json",
      ...getAuthHeaders(),
    },
  });

  if (!response.ok) {
    throw new Error(`获取座位信息失败: ${response.status}`);
  }

  return response.json() as Promise<Seat>;
}
