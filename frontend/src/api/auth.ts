import { API_BASE_URL } from "../constants/app";
import type { LoginRequest, LoginResponse } from "../types";
import { getAuthHeaders } from "../state/auth";

export async function login(request: LoginRequest): Promise<LoginResponse> {
  const response = await fetch(`${API_BASE_URL}/auth/login`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Accept: "application/json",
    },
    body: JSON.stringify(request),
  });

  if (!response.ok) {
    if (response.status === 401) {
      throw new Error("用户名或密码错误");
    }
    throw new Error(`登录失败: ${response.status}`);
  }

  return response.json() as Promise<LoginResponse>;
}

export async function getCurrentUser(): Promise<any> {
  const response = await fetch(`${API_BASE_URL}/auth/me`, {
    headers: {
      Accept: "application/json",
      ...getAuthHeaders(),
    },
  });

  if (!response.ok) {
    throw new Error(`获取用户信息失败: ${response.status}`);
  }

  return response.json();
}
