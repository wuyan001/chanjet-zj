<template>
  <el-dialog
    v-model="visible"
    :title="`编辑批次明细 - ${row.productName || ''}`"
    width="760px"
    append-to-body
    draggable
    :close-on-click-modal="false"
    @closed="onClosed"
  >
    <div class="lot-header">
      <div class="lot-header__info">
        <span>货品名称：{{ row.productName }}</span>
        <span
          >订货数量：{{ row.transQty ?? "" }} {{ row.transUomName || "" }}</span
        >
        <span v-if="row.productSpec">规格：{{ row.productSpec }}</span>
      </div>
      <div class="lot-header__summary">
        <span>
          过称数量：<b>{{ round2(totalQuantity) }}</b> {{ countUnit }}
        </span>
        <span>
          过称重量：<b>{{ round2(totalWeight) }}</b> {{ weightUnit }}
        </span>
        <el-button type="primary" size="small" @click="openStorageDialog">
          新增批次
        </el-button>
      </div>
    </div>

    <el-table
      v-loading="loading"
      :data="details"
      border
      size="small"
      row-key="_key"
      max-height="340"
      empty-text="暂无批次明细"
    >
      <el-table-column type="index" label="序号" width="55" align="center" />
      <el-table-column
        prop="lotNo"
        label="批次号"
        min-width="130"
        show-overflow-tooltip
      />
      <el-table-column
        prop="warehouseName"
        label="仓库"
        min-width="110"
        show-overflow-tooltip
      />
      <el-table-column label="实收数量" width="150">
        <template #default="{ row: detail }">
          <div class="cell-input">
            <span>{{ detail.actualCount }}</span>
            <span class="unit">{{ detailCountUnit(detail) }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="实收重量" width="170">
        <template #default="{ row: detail }">
          <div class="cell-input">
            <el-input-number
              :model-value="detail.actualWeight"
              :min="0"
              :controls="false"
              size="small"
              placeholder="实收重量"
              @update:model-value="val => onWeightChange(detail, val)"
            />
            <span class="unit">{{ detailWeightUnit(detail) }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="80" align="center">
        <template #default="{ $index }">
          <el-button
            type="danger"
            link
            size="small"
            @click="removeDetail($index)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="onSave"
        >保存</el-button
      >
    </template>
  </el-dialog>

  <el-dialog
    v-model="storageDialogVisible"
    title="选择批次"
    width="760px"
    draggable
    append-to-body
    :close-on-click-modal="false"
  >
    <div class="storage-search">
      <el-input
        v-model="storageKeyword"
        size="small"
        clearable
        placeholder="搜索批次号 / 货品名称 / 仓库"
      />
      <el-button
        type="primary"
        size="small"
        :loading="loadingStorages"
        @click="loadStorages"
      >
        刷新
      </el-button>
    </div>
    <el-table
      ref="storageTableRef"
      v-loading="loadingStorages"
      :data="filteredStorages"
      border
      size="small"
      row-key="id"
      max-height="360"
      empty-text="暂无可选批次"
      @selection-change="onStorageSelectionChange"
    >
      <el-table-column type="selection" width="48" :reserve-selection="true" />
      <el-table-column
        prop="lotNo"
        label="批次号"
        min-width="130"
        show-overflow-tooltip
      />
      <el-table-column
        prop="productName"
        label="货品名称"
        min-width="130"
        show-overflow-tooltip
      />
      <el-table-column
        prop="warehouseName"
        label="仓库"
        min-width="110"
        show-overflow-tooltip
      />
      <el-table-column label="剩余数量" width="140">
        <template #default="{ row: storage }">
          {{ storage.remainAuxOnHandQty }} {{ storage.auxUomName }}
        </template>
      </el-table-column>
      <el-table-column label="剩余重量" width="140">
        <template #default="{ row: storage }">
          {{ storage.remainBaseOnHandQty }} {{ storage.baseUomName }}
        </template>
      </el-table-column>
    </el-table>
    <template #footer>
      <el-button @click="storageDialogVisible = false">取消</el-button>
      <el-button
        type="primary"
        :disabled="!selectedStorages.length"
        @click="confirmSelectStorages"
      >
        确定选择（{{ selectedStorages.length }}）
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed, nextTick, ref, watch } from "vue";
import { ElMessageBox } from "element-plus";
import { message } from "@/utils/message";
import { http } from "@/utils/http";

defineOptions({ name: "ItemLotDialog" });

const props = defineProps<{
  modelValue: boolean;
  row: Record<string, any>;
}>();

const emit = defineEmits<{
  (e: "update:modelValue", value: boolean): void;
  (e: "success"): void;
}>();

const visible = computed({
  get: () => props.modelValue,
  set: val => emit("update:modelValue", val)
});

const loading = ref(false);
const saving = ref(false);
const details = ref<any[]>([]);

const storageDialogVisible = ref(false);
const loadingStorages = ref(false);
const storages = ref<any[]>([]);
const storageKeyword = ref("");
const selectedStorages = ref<any[]>([]);
const storageTableRef = ref();

const filteredStorages = computed(() => {
  const keyword = storageKeyword.value.trim().toLowerCase();
  if (!keyword) return storages.value;
  return storages.value.filter(storage =>
    [
      storage.lotNo,
      storage.productName,
      storage.warehouseName
      // storage.productCode
    ]
      .filter(val => val !== null && val !== undefined)
      .some(val => String(val).toLowerCase().includes(keyword))
  );
});

const onStorageSelectionChange = (rows: any[]) => {
  selectedStorages.value = rows;
};

// 打开/刷新选择弹窗后，将明细中已存在的批次与之前勾选的批次回显为选中状态
const syncStorageSelection = (prevSelectedIds: number[] = []) => {
  const existingIds = new Set(
    details.value.map(detail => Number(detail.storageId))
  );
  const checkedIds = new Set([
    ...selectedStorages.value.map(storage => Number(storage.id)),
    ...prevSelectedIds
  ]);
  filteredStorages.value.forEach(storage => {
    const id = Number(storage.id);
    if (existingIds.has(id) || checkedIds.has(id)) {
      storageTableRef.value?.toggleRowSelection?.(storage, true);
    }
  });
};

watch(storageKeyword, async () => {
  await nextTick();
  syncStorageSelection();
});

const isWeightUnit = (unit?: string) => {
  if (!unit) return false;
  const lower = unit.toLowerCase();
  return lower.includes("g") || lower.includes("克") || lower.includes("斤");
};

const itemWeightUnit = computed(() => {
  const row = props.row || {};
  if (isWeightUnit(row.transUomName)) return row.transUomName;
  if (isWeightUnit(row.trans2UomName)) return row.trans2UomName;
  return "kg";
});

const itemCountUnit = computed(() => {
  const row = props.row || {};
  if (row.transUomName && !isWeightUnit(row.transUomName)) {
    return row.transUomName;
  }
  if (row.trans2UomName && !isWeightUnit(row.trans2UomName)) {
    return row.trans2UomName;
  }
  return row.transUomName || "";
});

const weightUnit = computed(() => itemWeightUnit.value);
const countUnit = computed(() => itemCountUnit.value);

const detailWeightUnit = (detail: any) =>
  detail._weightUnit || detail.baseUomName || itemWeightUnit.value;

const detailCountUnit = (detail: any) =>
  detail._countUnit || itemCountUnit.value;

const round2 = (val: any) => {
  const num = Number(val);
  if (Number.isNaN(num)) return 0;
  return Math.round(num * 100) / 100;
};

const ratio = computed(() => {
  const val = Number(props.row?.ratio);
  return Number.isFinite(val) && val > 0 ? val : 1;
});

// 与 Android 端口径一致（BigDecimal DOWN 保留 2 位）：
// 1. trans2UomName 为称重单位：actualCount = actualWeight / ratio
// 2. 否则：actualCount = actualWeight * ratio
const calcCountByWeight = (weight: number) => {
  if (!Number.isFinite(weight)) return 0;
  const rawCents = isWeightUnit(props.row?.trans2UomName)
    ? (weight / ratio.value) * 100
    : weight * ratio.value * 100;
  const cents = Number(rawCents.toFixed(6));
  return Math.floor(cents + 1e-9) / 100;
};

// 实收数量不可手动输入，仅由实收重量 * ratio 自动计算
const onWeightChange = (detail: any, val: any) => {
  if (val === null || val === undefined || Number.isNaN(Number(val))) {
    detail.actualWeight = undefined;
    detail.actualCount = 0;
    return;
  }
  const weight = Number(val);
  detail.actualWeight = weight;
  detail.actualCount = calcCountByWeight(weight);
};

const totalQuantity = computed(() =>
  details.value.reduce((sum, item) => sum + (Number(item.actualCount) || 0), 0)
);

const totalWeight = computed(() =>
  details.value.reduce((sum, item) => sum + (Number(item.actualWeight) || 0), 0)
);

const normalizeDetail = (detail: any, index: number) => ({
  _key: detail.id ?? `d-${Date.now()}-${index}`,
  storageId: detail.storageId,
  inventoryLotId: detail.inventoryLotId,
  lotNo: detail.lotNo,
  productCode: detail.productCode,
  productName: detail.productName,
  baseUomName: detail.baseUomName,
  warehouseCode: detail.warehouseCode,
  warehouseName: detail.warehouseName,
  actualCount:
    detail.actualCount === null || detail.actualCount === undefined
      ? 0
      : Number(detail.actualCount),
  actualWeight:
    detail.actualWeight === null || detail.actualWeight === undefined
      ? 0
      : Number(detail.actualWeight),
  _countUnit: itemCountUnit.value,
  _weightUnit: detail.baseUomName || itemWeightUnit.value
});

const loadDetails = async () => {
  loading.value = true;
  try {
    const { data } = await http.get<any, any>(
      "/mordersale/customer/getItemByIdWithDetails",
      { params: { itemId: props.row?.id } }
    );
    details.value = (data || []).map((item: any, index: number) =>
      normalizeDetail(item, index)
    );
  } catch {
    details.value = [];
  } finally {
    loading.value = false;
  }
};

watch(
  () => props.modelValue,
  val => {
    if (val) {
      details.value = [];
      storages.value = [];
      loadDetails();
    }
  }
);

const onClosed = () => {
  details.value = [];
  storages.value = [];
  storageDialogVisible.value = false;
  storageKeyword.value = "";
  selectedStorages.value = [];
};

const loadStorages = async () => {
  const prevSelectedIds = selectedStorages.value.map(storage =>
    Number(storage.id)
  );
  loadingStorages.value = true;
  try {
    const { data } = await http.get<any, any>("/mstorage/list", {
      params: {
        productCode: props.row?.productCode,
        cutProduct: !!props.row?.cutProduct
      }
    });
    storages.value = data || [];
  } catch {
    storages.value = [];
  } finally {
    loadingStorages.value = false;
  }
  await nextTick();
  syncStorageSelection(prevSelectedIds);
};

const openStorageDialog = async () => {
  storageDialogVisible.value = true;
  storageKeyword.value = "";
  selectedStorages.value = [];
  storageTableRef.value?.clearSelection?.();
  await loadStorages();
};

const confirmSelectStorages = () => {
  if (!selectedStorages.value.length) {
    message("请选择批次", { type: "warning" });
    return;
  }
  let added = 0;
  let skipped = 0;
  selectedStorages.value.forEach(storage => {
    const exists = details.value.some(
      detail => Number(detail.storageId) === Number(storage.id)
    );
    if (exists) {
      skipped++;
      return;
    }
    const remainWeight =
      storage.remainBaseOnHandQty === null ||
      storage.remainBaseOnHandQty === undefined
        ? 0
        : Number(storage.remainBaseOnHandQty);
    details.value.push({
      _key: `s-${storage.id}-${Date.now()}`,
      storageId: storage.id,
      inventoryLotId: storage.inventoryLotId,
      lotNo: storage.lotNo,
      productCode: storage.productCode,
      productName: storage.productName,
      baseUomName: storage.baseUomName,
      warehouseCode: storage.warehouseCode,
      warehouseName: storage.warehouseName,
      actualCount: calcCountByWeight(remainWeight),
      actualWeight: remainWeight,
      _countUnit: storage.auxUomName || itemCountUnit.value,
      _weightUnit: storage.baseUomName || itemWeightUnit.value
    });
    added++;
  });
  if (added > 0) {
    message(
      `已添加 ${added} 个批次` + (skipped ? `，跳过已存在 ${skipped} 个` : ""),
      { type: "success" }
    );
  } else if (skipped > 0) {
    message("所选批次均已在明细中，请直接修改原行", { type: "warning" });
  }
  storageTableRef.value?.clearSelection?.();
  selectedStorages.value = [];
  storageDialogVisible.value = false;
};

const removeDetail = (index: number) => {
  details.value.splice(index, 1);
};

const validateDetails = () => {
  for (let i = 0; i < details.value.length; i++) {
    const detail = details.value[i];
    const weight = Number(detail.actualWeight);
    if (
      detail.actualWeight === undefined ||
      detail.actualWeight === null ||
      Number.isNaN(weight) ||
      weight < 0
    ) {
      message(`第 ${i + 1} 行实收重量不正确`, { type: "warning" });
      return false;
    }
  }
  return true;
};

const fetchDetails = async () => {
  const { data } = await http.get<any, any>(
    "/mordersale/customer/getItemByIdWithDetails",
    { params: { itemId: props.row?.id } }
  );
  return data || [];
};

const onSave = async () => {
  if (saving.value) return;
  if (!validateDetails()) return;

  const isEmpty = details.value.length === 0;
  if (isEmpty) {
    try {
      await ElMessageBox.confirm(
        "已删除全部批次明细，将按缺货处理（过称数量与过称重量记为0），是否继续保存？",
        "缺货确认",
        {
          confirmButtonText: "确认保存",
          cancelButtonText: "取消",
          type: "warning"
        }
      );
    } catch {
      return;
    }
  }

  const list_details = details.value.map(detail => ({
    storageId: detail.storageId,
    inventoryLotId: detail.inventoryLotId,
    lotNo: detail.lotNo,
    productCode: detail.productCode,
    productName: detail.productName,
    baseUomName: detail.baseUomName,
    warehouseCode: detail.warehouseCode,
    warehouseName: detail.warehouseName,
    actualCount: Number(detail.actualCount),
    actualWeight: Number(detail.actualWeight),
    lotCtrl: true
  }));

  const submitQuantity = isEmpty ? 0 : round2(totalQuantity.value);
  const submitWeight = isEmpty ? 0 : round2(totalWeight.value);
  const row = props.row || {};
  const payload = {
    id: row.id,
    orderId: row.orderId,
    lotCtrl: true,
    isWeigh: !!row.isWeigh,
    hasDoubleUnit: !!row.hasDoubleUnit,
    actualQuantity: String(submitQuantity),
    actualWeight: String(submitWeight),
    list_details
  };

  saving.value = true;
  try {
    // 未分拣走 saveGoods，已分拣走 updateGoodsActualWeight
    const saveUrl = row.finishTime
      ? "/mordersale/customer/updateGoodsActualWeight"
      : "/mordersale/customer/saveGoods";
    await http.post<any, any>(saveUrl, { data: payload });
    // 保存后重新拉取明细核对是否落库一致，避免后端静默失败未察觉
    try {
      const savedList = await fetchDetails();
      const savedQty = round2(
        savedList.reduce(
          (sum: number, item: any) => sum + (Number(item.actualCount) || 0),
          0
        )
      );
      const savedWeight = round2(
        savedList.reduce(
          (sum: number, item: any) => sum + (Number(item.actualWeight) || 0),
          0
        )
      );
      const consistent =
        savedList.length === list_details.length &&
        savedQty === submitQuantity &&
        savedWeight === submitWeight;
      if (consistent) {
        message("保存成功", { type: "success" });
      } else {
        message("保存结果异常，请刷新核对", { type: "warning" });
      }
    } catch {
      message("保存成功", { type: "success" });
    }
    emit("update:modelValue", false);
    emit("success");
  } catch {
    // 错误信息已由请求拦截器统一提示
  } finally {
    saving.value = false;
  }
};
</script>

<style scoped lang="scss">
.lot-header {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 12px;

  &__info {
    display: flex;
    gap: 24px;
    color: var(--el-text-color-regular);
  }

  &__summary {
    display: flex;
    align-items: center;
    gap: 24px;
    color: var(--el-text-color-primary);

    b {
      font-size: 15px;
      color: var(--el-color-primary);
    }
  }
}

.storage-search {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}

.cell-input {
  display: flex;
  align-items: center;
  gap: 6px;

  :deep(.el-input-number) {
    width: 100px;
  }
}

.unit {
  color: var(--el-text-color-regular);
  white-space: nowrap;
}
</style>
