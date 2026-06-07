<script setup lang="ts">
import { ref, computed, onMounted, watch } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import { getFloors, getSeatsByFloor, getRecommendedFloor } from "../api/seats";
import { getMyPreference, updatePreference } from "../api/preferences";
import { createReservation, getMyReservations } from "../api/reservations";
import { currentUserName, clearAuth } from "../state/auth";
import type { Seat, UserPreference, Reservation } from "../types";
import { RESERVATION_STATUS_LABELS } from "../types";

const router = useRouter();
const floors = ref<number[]>([]);
const currentFloor = ref<number>(1);
const seats = ref<Seat[]>([]);
const selectedSeat = ref<Seat | null>(null);
const preference = ref<UserPreference | null>(null);
const myReservations = ref<Reservation[]>([]);
const loading = ref(false);
const seatLoading = ref(false);
const activeTab = ref("seatmap");

const reserveDate = ref("");
const startTime = ref("08:00");
const endTime = ref("10:00");
const submitting = ref(false);

const timeOptions = [
  "08:00", "08:30", "09:00", "09:30", "10:00", "10:30",
  "11:00", "11:30", "12:00", "12:30", "13:00", "13:30",
  "14:00", "14:30", "15:00", "15:30", "16:00", "16:30",
  "17:00", "17:30", "18:00", "18:30", "19:00", "19:30",
  "20:00", "20:30", "21:00", "21:30", "22:00",
];

const preferredFloorLabel = computed(() => {
  if (!preference.value?.preferredFloor) return null;
  return `${preference.value.preferredFloor}楼`;
});

const preferredTypeLabel = computed(() => {
  if (!preference.value?.preferredSeatType) return null;
  const labels: Record<string, string> = {
    STUDY: "学习位",
    SOFA: "沙发位",
    DISCUSSION: "研讨位",
    SILENT: "静音位",
  };
  return labels[preference.value.preferredSeatType] || preference.value.preferredSeatType;
});

const preferredFeatures = computed(() => {
  const features: string[] = [];
  if (preference.value?.preferWindow) features.push("靠窗");
  if (preference.value?.preferPower) features.push("带电源");
  return features;
});

function getSeatTypeLabel(type: string): string {
  const labels: Record<string, string> = {
    STUDY: "学习位",
    SOFA: "沙发位",
    DISCUSSION: "研讨位",
    SILENT: "静音位",
  };
  return labels[type] || type;
}

function getSeatStatusClass(seat: Seat): string {
  const classes = ["seat-item"];
  if (seat.status !== "AVAILABLE") {
    classes.push("seat-unavailable");
  }
  if (selectedSeat.value?.id === seat.id) {
    classes.push("seat-selected");
  }
  if (seat.isPreferred) {
    classes.push("seat-preferred");
  }
  return classes.join(" ");
}

function getSeatTypeClass(type: string): string {
  return `seat-type-${type.toLowerCase()}`;
}

async function loadFloors() {
  try {
    floors.value = await getFloors();
  } catch (e: any) {
    ElMessage.error(e.message || "加载楼层失败");
  }
}

async function loadRecommendedFloor() {
  try {
    const recFloor = await getRecommendedFloor();
    if (floors.value.includes(recFloor)) {
      currentFloor.value = recFloor;
    }
  } catch (e: any) {
    console.warn("获取推荐楼层失败", e);
  }
}

async function loadSeats() {
  seatLoading.value = true;
  try {
    seats.value = await getSeatsByFloor(currentFloor.value, true);
  } catch (e: any) {
    ElMessage.error(e.message || "加载座位失败");
  } finally {
    seatLoading.value = false;
  }
}

async function loadPreference() {
  try {
    preference.value = await getMyPreference();
  } catch (e: any) {
    console.warn("加载偏好失败", e);
  }
}

async function loadReservations() {
  try {
    myReservations.value = await getMyReservations();
  } catch (e: any) {
    console.warn("加载预约记录失败", e);
  }
}

async function selectFloor(floor: number) {
  currentFloor.value = floor;
  selectedSeat.value = null;
  await loadSeats();
}

function selectSeat(seat: Seat) {
  if (seat.status !== "AVAILABLE") {
    ElMessage.warning("该座位暂不可用");
    return;
  }
  selectedSeat.value = seat;
}

async function handleReserve() {
  if (!selectedSeat.value) {
    ElMessage.warning("请先选择座位");
    return;
  }
  if (!reserveDate.value) {
    ElMessage.warning("请选择预约日期");
    return;
  }
  if (startTime.value >= endTime.value) {
    ElMessage.warning("结束时间必须晚于开始时间");
    return;
  }

  const seat = selectedSeat.value;
  try {
    await ElMessageBox.confirm(
      `确认预约 ${seat.seatCode} (${getSeatTypeLabel(seat.seatType)})？\n时间：${reserveDate.value} ${startTime.value} - ${endTime.value}`,
      "确认预约",
      { type: "info" }
    );
  } catch {
    return;
  }

  submitting.value = true;
  try {
    await createReservation({
      seatId: seat.id,
      reserveDate: reserveDate.value,
      startTime: startTime.value,
      endTime: endTime.value,
    });
    ElMessage.success("预约成功！系统已根据此次预约更新您的偏好");
    selectedSeat.value = null;
    await Promise.all([loadSeats(), loadPreference(), loadReservations()]);
  } catch (e: any) {
    ElMessage.error(e.message || "预约失败");
  } finally {
    submitting.value = false;
  }
}

async function setManualPreferenceFloor() {
  if (!preference.value) return;
  try {
    const { value } = await ElMessageBox.prompt(
      "设置偏好楼层（输入1-3）",
      "手动设置偏好",
      {
        inputValue: preference.value.preferredFloor?.toString() || "",
        inputValidator: (value: string) => {
          const num = parseInt(value);
          if (isNaN(num) || num < 1 || num > 3) {
            return "请输入1-3之间的数字";
          }
          return true;
        },
      }
    );
    preference.value = await updatePreference({
      preferredFloor: parseInt(value),
    });
    ElMessage.success("偏好已更新");
  } catch {
  }
}

async function clearManualPreference() {
  if (!preference.value) return;
  try {
    await ElMessageBox.confirm("确定清除手动设置的偏好吗？", "确认清除", {
      type: "warning",
    });
    preference.value = await updatePreference({
      preferredFloor: undefined as any,
      preferredSeatType: undefined as any,
      preferredArea: undefined as any,
      preferWindow: undefined as any,
      preferPower: undefined as any,
    });
    ElMessage.success("已清除手动偏好，将使用系统自动计算的偏好");
    await loadSeats();
  } catch {
  }
}

function handleLogout() {
  clearAuth();
  router.push("/login");
}

onMounted(async () => {
  const today = new Date().toISOString().split("T")[0];
  reserveDate.value = today;

  loading.value = true;
  try {
    await Promise.all([loadFloors(), loadPreference()]);
    await loadRecommendedFloor();
    await loadSeats();
    await loadReservations();
  } finally {
    loading.value = false;
  }
});

watch(currentFloor, () => {
  loadSeats();
});

watch(activeTab, (newTab) => {
  if (newTab === "reservations") {
    loadReservations();
  }
});
</script>

<template>
  <div class="reservation-page">
    <header class="page-header">
      <div class="header-left">
        <span class="brand-icon">📚</span>
        <h1>座位预约</h1>
      </div>
      <div class="header-right">
        <span class="user-greeting">👋 欢迎，{{ currentUserName }}</span>
        <el-button type="danger" text @click="handleLogout">退出登录</el-button>
      </div>
    </header>

    <div v-if="loading" class="loading-container">
      <el-icon class="loading-icon"><Loading /></el-icon>
      <p>加载中...</p>
    </div>

    <div v-else class="page-content">
      <aside class="sidebar">
        <div class="preference-panel">
          <div class="panel-title">
            <el-icon><Star /></el-icon>
            <span>我的偏好</span>
          </div>

          <div v-if="preference && preference.totalReservations > 0" class="preference-content">
            <p class="stats-note">
              基于 {{ preference.totalReservations }} 次历史预约自动归纳
            </p>

            <div class="preference-tags">
              <el-tag
                v-if="preferredFloorLabel"
                type="success"
                effect="light"
                class="pref-tag"
              >
                🏢 {{ preferredFloorLabel }}
              </el-tag>
              <el-tag
                v-if="preferredTypeLabel"
                type="primary"
                effect="light"
                class="pref-tag"
              >
                🪑 {{ preferredTypeLabel }}
              </el-tag>
              <el-tag
                v-for="feat in preferredFeatures"
                :key="feat"
                type="warning"
                effect="light"
                class="pref-tag"
              >
                ⭐ {{ feat }}
              </el-tag>
            </div>

            <div class="preference-stats" v-if="preference.floorStats.length > 0">
              <p class="stats-title">楼层分布：</p>
              <div class="stat-bars">
                <div
                  v-for="stat in preference.floorStats.slice(0, 3)"
                  :key="stat.key"
                  class="stat-bar"
                >
                  <span class="stat-label">{{ stat.key }}</span>
                  <div class="bar-track">
                    <div
                      class="bar-fill"
                      :style="{ width: stat.percentage + '%' }"
                    ></div>
                  </div>
                  <span class="stat-value">{{ stat.percentage }}%</span>
                </div>
              </div>
            </div>

            <div class="preference-actions">
              <el-button size="small" type="primary" text @click="setManualPreferenceFloor">
                手动设置偏好
              </el-button>
              <el-button size="small" type="danger" text @click="clearManualPreference">
                重置偏好
              </el-button>
            </div>
          </div>

          <div v-else class="no-preference">
            <p>暂无偏好记录</p>
            <p class="hint">完成几次预约后，系统将自动归纳您的偏好</p>
          </div>
        </div>

        <div class="legend-panel">
          <div class="panel-title">
            <el-icon><InfoFilled /></el-icon>
            <span>图例说明</span>
          </div>
          <div class="legend-list">
            <div class="legend-item">
              <div class="legend-box seat-preferred"></div>
              <span>我的偏好</span>
            </div>
            <div class="legend-item">
              <div class="legend-box seat-available"></div>
              <span>空闲可用</span>
            </div>
            <div class="legend-item">
              <div class="legend-box seat-unavailable"></div>
              <span>已被占用</span>
            </div>
            <div class="legend-item">
              <div class="legend-box seat-selected"></div>
              <span>已选中</span>
            </div>
          </div>
          <div class="type-legend">
            <p class="stats-title">座位类型：</p>
            <div class="legend-list">
              <div class="legend-item">
                <div class="legend-box seat-type-study"></div>
                <span>学习位</span>
              </div>
              <div class="legend-item">
                <div class="legend-box seat-type-sofa"></div>
                <span>沙发位</span>
              </div>
              <div class="legend-item">
                <div class="legend-box seat-type-discussion"></div>
                <span>研讨位</span>
              </div>
              <div class="legend-item">
                <div class="legend-box seat-type-silent"></div>
                <span>静音位</span>
              </div>
            </div>
          </div>
        </div>
      </aside>

      <main class="main-content">
        <el-tabs v-model="activeTab" class="main-tabs">
          <el-tab-pane label="座位图" name="seatmap">
            <div class="floor-selector">
              <span class="selector-label">选择楼层：</span>
              <el-radio-group v-model="currentFloor" @change="selectFloor">
                <el-radio-button
                  v-for="floor in floors"
                  :key="floor"
                  :value="floor"
                  :class="{ 'is-preferred': preference?.preferredFloor === floor }"
                >
                  {{ floor }}楼
                  <el-tag
                    v-if="preference?.preferredFloor === floor"
                    type="success"
                    size="small"
                    effect="dark"
                    class="pref-badge"
                  >
                    推荐
                  </el-tag>
                </el-radio-button>
              </el-radio-group>
            </div>

            <div class="seat-map-container" v-loading="seatLoading">
              <div class="seat-map">
                <div
                  v-for="seat in seats"
                  :key="seat.id"
                  :class="[getSeatStatusClass(seat), getSeatTypeClass(seat.seatType)]"
                  :style="{
                    left: seat.positionX + 'px',
                    top: seat.positionY + 'px',
                    width: seat.width + 'px',
                    height: seat.height + 'px',
                  }"
                  @click="selectSeat(seat)"
                >
                  <span class="seat-code">{{ seat.seatCode.split('-')[1] }}</span>
                  <el-tooltip
                    v-if="seat.isPreferred"
                    placement="top"
                    :content="'⭐ ' + (seat.matchReason || '偏好座位')"
                  >
                    <span class="pref-indicator">★</span>
                  </el-tooltip>
                  <el-tooltip
                    v-if="seat.hasWindow || seat.hasPower"
                    placement="top"
                  >
                    <span class="features-indicator">
                      <span v-if="seat.hasWindow">🪟</span>
                      <span v-if="seat.hasPower">🔌</span>
                    </span>
                  </el-tooltip>
                </div>

                <div class="map-labels">
                  <div class="window-label">⬛ 窗户</div>
                  <div class="door-label">🚪 入口</div>
                </div>
              </div>
            </div>

            <div v-if="selectedSeat" class="reservation-form">
              <div class="selected-seat-info">
                <h3>
                  已选座位：{{ selectedSeat.seatCode }}
                  <el-tag
                    v-if="selectedSeat.isPreferred"
                    type="success"
                    effect="dark"
                    size="small"
                  >
                    ⭐ 我的偏好
                  </el-tag>
                </h3>
                <p v-if="selectedSeat.matchReason" class="match-reason">
                  匹配原因：{{ selectedSeat.matchReason }}
                </p>
                <p class="seat-details">
                  {{ currentFloor }}楼 · {{ selectedSeat.areaZone }} ·
                  {{ getSeatTypeLabel(selectedSeat.seatType) }}
                  <span v-if="selectedSeat.hasWindow"> · 靠窗</span>
                  <span v-if="selectedSeat.hasPower"> · 带电源</span>
                </p>
              </div>

              <el-form :inline="true" class="time-form">
                <el-form-item label="预约日期">
                  <el-date-picker
                    v-model="reserveDate"
                    type="date"
                    placeholder="选择日期"
                    value-format="YYYY-MM-DD"
                    :disabled-date="(d: Date) => d < new Date(new Date().setHours(0,0,0,0))"
                  />
                </el-form-item>
                <el-form-item label="开始时间">
                  <el-select v-model="startTime" placeholder="选择开始时间">
                    <el-option
                      v-for="t in timeOptions"
                      :key="t"
                      :label="t"
                      :value="t"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="结束时间">
                  <el-select v-model="endTime" placeholder="选择结束时间">
                    <el-option
                      v-for="t in timeOptions"
                      :key="t"
                      :label="t"
                      :value="t"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button
                    type="primary"
                    size="large"
                    :loading="submitting"
                    @click="handleReserve"
                  >
                    确认预约
                  </el-button>
                </el-form-item>
              </el-form>
            </div>
          </el-tab-pane>

          <el-tab-pane label="我的预约" name="reservations">
            <div class="reservations-list">
              <el-empty v-if="myReservations.length === 0" description="暂无预约记录" />
              <el-card
                v-for="r in myReservations"
                :key="r.id"
                class="reservation-card"
                :shadow="'hover'"
              >
                <div class="card-header">
                  <span class="seat-code">{{ r.seatCode }}</span>
                  <el-tag
                    :type="{
                      RESERVED: 'warning',
                      CHECKED_IN: 'success',
                      COMPLETED: 'info',
                      CANCELLED: 'danger',
                      EXPIRED: 'info',
                    }[r.status] || 'info'"
                  >
                    {{ RESERVATION_STATUS_LABELS[r.status] || r.status }}
                  </el-tag>
                </div>
                <div class="card-body">
                  <p>📅 {{ r.reserveDate }} {{ r.startTime }} - {{ r.endTime }}</p>
                  <p>📍 {{ r.floor }}楼 · {{ r.areaZone }} · {{ getSeatTypeLabel(r.seatType) }}</p>
                </div>
              </el-card>
            </div>
          </el-tab-pane>
        </el-tabs>
      </main>
    </div>
  </div>
</template>

<style scoped>
.reservation-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 32px;
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-icon {
  font-size: 28px;
}

.header-left h1 {
  margin: 0;
  font-size: 20px;
  color: #1a1a2e;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-greeting {
  color: #666;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px;
  color: #999;
}

.loading-icon {
  font-size: 48px;
  margin-bottom: 16px;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.page-content {
  display: flex;
  gap: 24px;
  padding: 24px 32px;
  max-width: 1600px;
  margin: 0 auto;
}

.sidebar {
  width: 320px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.preference-panel,
.legend-panel {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.panel-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 16px;
}

.stats-note {
  color: #999;
  font-size: 12px;
  margin: 0 0 12px 0;
}

.preference-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}

.pref-tag {
  font-size: 13px;
}

.stats-title {
  font-size: 13px;
  color: #666;
  margin: 0 0 8px 0;
}

.stat-bars {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.stat-bar {
  display: flex;
  align-items: center;
  gap: 8px;
}

.stat-label {
  width: 40px;
  font-size: 12px;
  color: #666;
}

.bar-track {
  flex: 1;
  height: 8px;
  background: #f0f0f0;
  border-radius: 4px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #67c23a, #85ce61);
  border-radius: 4px;
  transition: width 0.3s ease;
}

.stat-value {
  width: 45px;
  text-align: right;
  font-size: 12px;
  color: #999;
}

.preference-actions {
  display: flex;
  gap: 8px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.no-preference {
  text-align: center;
  color: #999;
  padding: 20px 0;
}

.no-preference .hint {
  font-size: 12px;
  margin-top: 8px;
}

.legend-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
  color: #666;
}

.legend-box {
  width: 24px;
  height: 24px;
  border-radius: 4px;
  border: 2px solid #ddd;
}

.legend-box.seat-preferred {
  background: linear-gradient(135deg, #ffd700, #ffb800);
  border-color: #e6a800;
  box-shadow: 0 0 8px rgba(255, 215, 0, 0.5);
}

.legend-box.seat-available {
  background: #67c23a;
  border-color: #529b2e;
}

.legend-box.seat-unavailable {
  background: #c0c4cc;
  border-color: #909399;
}

.legend-box.seat-selected {
  background: #409eff;
  border-color: #337ecc;
  box-shadow: 0 0 8px rgba(64, 158, 255, 0.5);
}

.legend-box.seat-type-study {
  background: #b3d8ff;
  border-color: #409eff;
}

.legend-box.seat-type-sofa {
  background: #d1d5db;
  border-color: #6b7280;
}

.legend-box.seat-type-discussion {
  background: #fed7aa;
  border-color: #f97316;
}

.legend-box.seat-type-silent {
  background: #c4b5fd;
  border-color: #8b5cf6;
}

.type-legend {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.main-content {
  flex: 1;
  min-width: 0;
}

.main-tabs {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.floor-selector {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
}

.selector-label {
  font-weight: 500;
  color: #606266;
}

.is-preferred {
  background: linear-gradient(135deg, #f0f9ff, #e0f2fe);
}

.pref-badge {
  margin-left: 8px;
}

.seat-map-container {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 24px;
  min-height: 400px;
  margin-bottom: 24px;
}

.seat-map {
  position: relative;
  width: 340px;
  height: 320px;
  margin: 0 auto;
  background: linear-gradient(135deg, #f0f4f8 0%, #e2e8f0 100%);
  border-radius: 8px;
  border: 1px solid #cbd5e0;
}

.seat-item {
  position: absolute;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s ease;
  border: 2px solid #ddd;
  font-size: 11px;
  font-weight: 600;
}

.seat-item:hover {
  transform: scale(1.1);
  z-index: 10;
}

.seat-item.seat-type-study {
  background: #b3d8ff;
  border-color: #409eff;
}

.seat-item.seat-type-sofa {
  background: #d1d5db;
  border-color: #6b7280;
  border-radius: 12px;
}

.seat-item.seat-type-discussion {
  background: #fed7aa;
  border-color: #f97316;
}

.seat-item.seat-type-silent {
  background: #c4b5fd;
  border-color: #8b5cf6;
}

.seat-item.seat-preferred {
  background: linear-gradient(135deg, #ffd700, #ffb800) !important;
  border-color: #e6a800 !important;
  box-shadow: 0 0 12px rgba(255, 215, 0, 0.6);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { box-shadow: 0 0 12px rgba(255, 215, 0, 0.6); }
  50% { box-shadow: 0 0 20px rgba(255, 215, 0, 0.8); }
}

.seat-item.seat-unavailable {
  background: #c0c4cc !important;
  border-color: #909399 !important;
  cursor: not-allowed;
  opacity: 0.6;
}

.seat-item.seat-unavailable:hover {
  transform: none;
}

.seat-item.seat-selected {
  background: #409eff !important;
  border-color: #337ecc !important;
  color: white;
  box-shadow: 0 0 12px rgba(64, 158, 255, 0.6);
}

.seat-item.seat-selected .seat-code {
  color: white;
}

.seat-code {
  color: #1a1a2e;
  z-index: 2;
}

.seat-preferred .seat-code {
  color: #1a1a2e;
  font-weight: 700;
}

.pref-indicator {
  position: absolute;
  top: -6px;
  right: -6px;
  font-size: 14px;
  color: #ff6b00;
  z-index: 3;
}

.features-indicator {
  position: absolute;
  bottom: -4px;
  right: -4px;
  font-size: 10px;
  display: flex;
  gap: 1px;
}

.map-labels {
  position: absolute;
  font-size: 11px;
  color: #999;
}

.window-label {
  position: absolute;
  top: 2px;
  left: 50%;
  transform: translateX(-50%);
}

.door-label {
  position: absolute;
  bottom: 4px;
  right: 8px;
}

.reservation-form {
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  border: 1px solid #7dd3fc;
  border-radius: 8px;
  padding: 20px;
}

.selected-seat-info h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #0369a1;
  display: flex;
  align-items: center;
  gap: 12px;
}

.match-reason {
  color: #059669;
  font-size: 14px;
  margin: 0 0 8px 0;
}

.seat-details {
  color: #64748b;
  margin: 0 0 16px 0;
}

.time-form {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  align-items: flex-end;
}

.reservations-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.reservation-card {
  border-radius: 8px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.card-header .seat-code {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a2e;
}

.card-body p {
  margin: 4px 0;
  color: #64748b;
  font-size: 14px;
}
</style>
