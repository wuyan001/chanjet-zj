<template>
  <el-dialog
    v-model="visible"
    title="编辑分拣数据"
    width="420px"
    append-to-body
    :close-on-click-modal="false"
    @closed="onClosed"
  >
    <el-form label-width="92px">
      <el-form-item label="货品名称">
        <span class="font-medium">{{ row.productName }}</span>
      </el-form-item>
      <el-form-item label="订货数量">
        <span>{{ row.transQty ?? "" }} {{ row.transUomName || "" }}</span>
      </el-form-item>
      <el-form-item v-if="showQuantity" label="过称数量" required>
        <el-input-number
          v-model="form.actualQuantity"
          class="qty-input"
          :min="0"
          :controls="false"
          placeholder="请输入过称数量"
        />
        <span v-if="countUnit" class="unit">{{ countUnit }}</span>
      </el-form-item>
      <el-form-item v-if="showWeight" label="过称重量" required>
        <el-input-number
          v-model="form.actualWeight"
          class="qty-input"
          :min="0"
          :controls="false"
          placeholder="请输入过称重量"
        />
        <span v-if="weightUnit" class="unit">{{ weightUnit }}</span>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="onSave"
        >保存</el-button
      >
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed, reactive, ref, watch } from "vue";
import { message } from "@/utils/message";
import { http } from "@/utils/http";

defineOptions({ name: "ItemEditDialog" });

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

const saving = ref(false);
const form = reactive<{
  actualQuantity: number | undefined;
  actualWeight: number | undefined;
}>({
  actualQuantity: undefined,
  actualWeight: undefined
});

const toNumberOrUndefined = (val: any) => {
  if (val === null || val === undefined || val === "") return undefined;
  const num = Number(val);
  return Number.isNaN(num) ? undefined : num;
};

const isWeightUnit = (unit?: string) => {
  if (!unit) return false;
  const lower = unit.toLowerCase();
  return lower.includes("g") || lower.includes("克") || lower.includes("斤");
};

const weightUnit = computed(() => {
  const row = props.row || {};
  if (isWeightUnit(row.transUomName)) return row.transUomName;
  if (isWeightUnit(row.trans2UomName)) return row.trans2UomName;
  return "kg";
});

const countUnit = computed(() => {
  const row = props.row || {};
  if (row.transUomName && !isWeightUnit(row.transUomName)) {
    return row.transUomName;
  }
  if (row.trans2UomName && !isWeightUnit(row.trans2UomName)) {
    return row.trans2UomName;
  }
  return row.transUomName || "";
});

const showQuantity = computed(() => {
  const row = props.row || {};
  return !row.isWeigh || !!row.hasDoubleUnit;
});

const showWeight = computed(() => {
  const row = props.row || {};
  return !!row.isWeigh || !!row.hasDoubleUnit;
});

const initForm = () => {
  const row = props.row || {};
  form.actualQuantity = toNumberOrUndefined(row.actualQuantity);
  form.actualWeight = toNumberOrUndefined(row.actualWeight);
};

watch(
  () => props.modelValue,
  val => {
    if (val) initForm();
  }
);

const onClosed = () => {
  initForm();
};

const onSave = async () => {
  if (saving.value) return;
  if (showQuantity.value) {
    if (
      form.actualQuantity === undefined ||
      form.actualQuantity === null ||
      Number.isNaN(Number(form.actualQuantity)) ||
      Number(form.actualQuantity) < 0
    ) {
      message("请输入正确的过称数量", { type: "warning" });
      return;
    }
  }
  if (showWeight.value) {
    if (
      form.actualWeight === undefined ||
      form.actualWeight === null ||
      Number.isNaN(Number(form.actualWeight)) ||
      Number(form.actualWeight) < 0
    ) {
      message("请输入正确的过称重量", { type: "warning" });
      return;
    }
  }

  const row = props.row || {};
  const payload = {
    id: row.id,
    orderId: row.orderId,
    isWeigh: !!row.isWeigh,
    hasDoubleUnit: !!row.hasDoubleUnit,
    lotCtrl: false,
    actualQuantity: showQuantity.value
      ? String(form.actualQuantity)
      : (row.actualQuantity ?? null),
    actualWeight: showWeight.value
      ? String(form.actualWeight)
      : (row.actualWeight ?? null)
  };

  saving.value = true;
  try {
    // 未分拣走 saveGoods，已分拣走 updateGoodsActualWeight
    const saveUrl = row.finishTime
      ? "/mordersale/customer/updateGoodsActualWeight"
      : "/mordersale/customer/saveGoods";
    await http.post<any, any>(saveUrl, {
      data: payload
    });
    message("保存成功", { type: "success" });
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
.qty-input {
  width: 180px;
}

.unit {
  margin-left: 8px;
  color: var(--el-text-color-regular);
  white-space: nowrap;
}
</style>
