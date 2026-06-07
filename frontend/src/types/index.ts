export interface FeatureItem {
  id: number;
  title: string;
  description: string;
  status: string;
  metric: string;
}

export interface KpiItem {
  label: string;
  value: string;
  trend: string;
  tone: string;
}

export interface OperationRecord {
  key: string;
  name: string;
  owner: string;
  status: string;
  metric: string;
  priority: string;
}

export interface OverviewResponse {
  appName: string;
  appCode: string;
  description: string;
  features: FeatureItem[];
  kpis: KpiItem[];
  records: OperationRecord[];
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  tokenType: string;
  expiresIn: number;
  userId: number;
  username: string;
  realName: string;
}

export interface PreferenceStatsItem {
  key: string;
  label: string;
  count: number;
  percentage: number;
}

export interface UserPreference {
  userId: number;
  preferredFloor: number | null;
  preferredSeatType: string | null;
  preferredArea: string | null;
  preferWindow: boolean | null;
  preferPower: boolean | null;
  totalReservations: number;
  floorStats: PreferenceStatsItem[];
  seatTypeStats: PreferenceStatsItem[];
  areaStats: PreferenceStatsItem[];
}

export interface Seat {
  id: number;
  seatCode: string;
  floor: number;
  areaZone: string;
  seatType: string;
  hasWindow: boolean;
  hasPower: boolean;
  positionX: number;
  positionY: number;
  width: number;
  height: number;
  status: string;
  description: string;
  isPreferred: boolean;
  matchReason: string | null;
}

export interface CreateReservationRequest {
  seatId: number;
  reserveDate: string;
  startTime: string;
  endTime: string;
}

export interface Reservation {
  id: number;
  userId: number;
  seatId: number;
  seatCode: string;
  floor: number;
  areaZone: string;
  seatType: string;
  reserveDate: string;
  startTime: string;
  endTime: string;
  status: string;
  qrCode: string;
}

export interface User {
  id: number;
  username: string;
  realName: string;
  studentNo: string;
  phone: string;
  email: string;
  status: string;
}

export const SEAT_TYPE_LABELS: Record<string, string> = {
  STUDY: "学习位",
  SOFA: "沙发位",
  DISCUSSION: "研讨位",
  SILENT: "静音位",
};

export const RESERVATION_STATUS_LABELS: Record<string, string> = {
  RESERVED: "已预约",
  CHECKED_IN: "使用中",
  COMPLETED: "已完成",
  CANCELLED: "已取消",
  EXPIRED: "已过期",
};

export const SEAT_STATUS_LABELS: Record<string, string> = {
  AVAILABLE: "空闲",
  OCCUPIED: "使用中",
  MAINTENANCE: "维护中",
};
