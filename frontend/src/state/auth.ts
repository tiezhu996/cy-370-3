import { ref, computed } from "vue";
import type { LoginResponse, User } from "../types";

const STORAGE_KEY = "ldlibseat_auth";

interface AuthState {
  token: string | null;
  userId: number | null;
  username: string | null;
  realName: string | null;
  user: User | null;
}

function loadAuth(): AuthState {
  try {
    const saved = localStorage.getItem(STORAGE_KEY);
    if (saved) {
      return JSON.parse(saved);
    }
  } catch (e) {
    console.warn("Failed to load auth state", e);
  }
  return {
    token: null,
    userId: null,
    username: null,
    realName: null,
    user: null,
  };
}

const state = ref<AuthState>(loadAuth());

export const isLoggedIn = computed(() => state.value.token !== null);
export const currentUserId = computed(() => state.value.userId);
export const currentUserName = computed(() => state.value.realName);
export const authToken = computed(() => state.value.token);

export function setAuth(response: LoginResponse) {
  state.value = {
    token: response.token,
    userId: response.userId,
    username: response.username,
    realName: response.realName,
    user: null,
  };
  localStorage.setItem(STORAGE_KEY, JSON.stringify(state.value));
}

export function clearAuth() {
  state.value = {
    token: null,
    userId: null,
    username: null,
    realName: null,
    user: null,
  };
  localStorage.removeItem(STORAGE_KEY);
}

export function getAuthHeaders(): Record<string, string> {
  if (state.value.token) {
    return { Authorization: `Bearer ${state.value.token}` };
  }
  return {};
}
