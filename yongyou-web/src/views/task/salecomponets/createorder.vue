<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import dayjs from "dayjs";
import { http } from "@/utils/http";
import { message } from "@/utils/message";
import { emitter } from "@/utils/mitt";
import { useMultiTagsStoreHook } from "@/store/modules/multiTags";

defineOptions({
  name: "SaleOrderCreate"
});

interface GoodsUomOption {
  uomId?: number;
  uomName: string;
  base: boolean;
  floating: boolean;
  conversionRate?: number | null;
  retailPrice?: number | null;
}

interface GoodsRecord {
  id: number;
  code: string;
  name: string;
  specNo?: string;
  baseUomName?: string;
  baseUomRetailPrice?: number | null;
  taxRate?: number | null;
  defaultWarehouseCode?: string;
  defaultWarehouseName?: string;
  isMultiUomEnabled?: boolean;
  auxUomIsFloating?: boolean;
  auxUomName?: string;
  salesUomName?: string;
  conversionRate?: number | null;
  auxUomRetailPrice?: number | null;
  uomOptions?: GoodsUomOption[];
}

interface CustomerRecord {
  id: number;
  code: string;
  name: string;
}

interface WarehouseOption {
  warehouseCode: string;
  warehouseName: string;
}

interface OrderLineRow {
  uid: number;
  productCode: string;
  productName: string;
  productSpecNo: string;
  baseUomName: string;
  baseUomRetailPrice: number;
  isMultiUomEnabled: boolean;
  auxUomIsFloating: boolean;
  auxUomName: string;
  conversionRate: number | null;
  taxRate: number;
  uomOptions: GoodsUomOption[];
  transUomName: string;
  transQty: number;
  trans2UomName: string;
  trans2Qty: number | null;
  price: number;
  amount: number;
  warehouseCode: string;
  warehouseName: string;
  isFreeGift: boolean;
  comments: string;
  goodsSearchOptions: GoodsRecord[];
}

const router = useRouter();
const configLoading = ref(false);
const submitting = ref(false);
const supported = ref(true);

const customerLoading = ref(false);
const customerOptions = ref<CustomerRecord[]>([]);
const warehouseOptions = ref<WarehouseOption[]>([]);
const defaultGoodsOptions = ref<GoodsRecord[]>([]);

let rowUidSeq = 1;
let currentRequestId: string | null = null;

const noteTypeOptions = [
  { label: "不开票", value: "NO_INVOICE" },
  { label: "增值税普通发票", value: "NORMORL_INVOICE" },
  { label: "增值税专用发票", value: "SPECIAL_INVOICE" },
  { label: "其他票据", value: "RECEIPT" }
];

const form = reactive({
  soldToCustCode: "",
  soldToCustName: "",
  bizDate: dayjs().format("YYYY-MM-DD"),
  expectedDeliveryDate: dayjs().format("YYYY-MM-DD"),
  warehouseCode: "",
  warehouseName: "",
  expenseNoteTypeEnum: "NO_INVOICE",
  comments: ""
});

function createEmptyRow(): OrderLineRow {
  return {
    uid: rowUidSeq++,
    productCode: "",
    productName: "",
    productSpecNo: "",
    baseUomName: "",
    baseUomRetailPrice: 0,
    isMultiUomEnabled: false,
    auxUomIsFloating: false,
    auxUomName: "",
    conversionRate: null,
    taxRate: 0,
    uomOptions: [],
    transUomName: "",
    transQty: 1,
    trans2UomName: "",
    trans2Qty: null,
    price: 0,
    amount: 0,
    warehouseCode: form.warehouseCode || "",
    warehouseName: form.warehouseName || "",
    isFreeGift: false,
    comments: "",
    goodsSearchOptions: [...defaultGoodsOptions.value]
  };
}

const rows = ref<OrderLineRow[]>([]);

function generateRequestId(): string {
  if (typeof crypto !== "undefined" && typeof crypto.randomUUID === "function") {
    return crypto.randomUUID();
  }
  return (
    "web-" +
    Date.now().toString(36) +
    "-" +
    Math.random().toString(36).slice(2, 10)
  );
}

function markFormDirty() {
  currentRequestId = null;
}

function roundNum(val: number, decimals = 2): number {
  if (!Number.isFinite(val)) return 0;
  const factor = Math.pow(10, decimals);
  return Math.round(val * factor) / factor;
}

function getSelectedUomOption(row: OrderLineRow): GoodsUomOption | undefined {
  return row.uomOptions.find(opt => opt.uomName === row.transUomName);
}

function computeUnitPrice(row: OrderLineRow, uomName: string): number {
  const opt = row.uomOptions.find(o => o.uomName === uomName);
  if (opt) {
    if (opt.retailPrice !== null && opt.retailPrice !== undefined) {
      return roundNum(Number(opt.retailPrice), 2);
    }
    const rate = opt.base ? 1 : Number(opt.conversionRate || 0);
    if (row.baseUomRetailPrice > 0 && rate > 0) {
      return roundNum(row.baseUomRetailPrice * rate, 2);
    }
  }
  return roundNum(row.baseUomRetailPrice || 0, 2);
}

function recalcRowSecondaryAndAmount(
  row: OrderLineRow,
  preserveFloatingQty = false
) {
  const qty = Number(row.transQty || 0);
  const price = row.isFreeGift ? 0 : Number(row.price || 0);
  row.amount = roundNum(qty * price, 2);

  if (!row.isMultiUomEnabled) {
    row.trans2UomName = "";
    row.trans2Qty = null;
    return;
  }

  const selectedOpt = getSelectedUomOption(row);
  const convRate = Number(
    selectedOpt?.conversionRate || row.conversionRate || 0
  );
  if (selectedOpt?.base) {
    row.trans2UomName = row.auxUomName || "";
    if (
      !(preserveFloatingQty && row.auxUomIsFloating && row.trans2Qty !== null)
    ) {
      row.trans2Qty =
        row.conversionRate && row.conversionRate > 0
          ? roundNum(qty / row.conversionRate, 4)
          : null;
    }
  } else {
    row.trans2UomName = row.baseUomName || "";
    if (
      !(preserveFloatingQty && row.auxUomIsFloating && row.trans2Qty !== null)
    ) {
      row.trans2Qty = convRate > 0 ? roundNum(qty * convRate, 4) : null;
    }
  }
}

function formatUomOptionLabel(row: OrderLineRow, opt: GoodsUomOption): string {
  if (opt.base) {
    return `${opt.uomName} (主单位)`;
  }
  if (opt.conversionRate && row.baseUomName) {
    return `${opt.uomName} (1${opt.uomName}=${opt.conversionRate}${row.baseUomName})`;
  }
  return opt.uomName;
}

const totalItemCount = computed(
  () => rows.value.filter(r => !!r.productCode).length
);

const totalAmount = computed(() =>
  roundNum(
    rows.value.reduce((sum, r) => sum + Number(r.amount || 0), 0),
    2
  ).toFixed(2)
);

async function loadCreateConfig() {
  configLoading.value = true;
  try {
    const res = await http.get<any, any>("/ordersale/createConfig");
    if (res.code === 200 && res.data) {
      supported.value = Boolean(res.data.supported);
      warehouseOptions.value = res.data.warehouses || [];
      if (warehouseOptions.value.length === 1 && !form.warehouseCode) {
        form.warehouseCode = warehouseOptions.value[0].warehouseCode;
        form.warehouseName = warehouseOptions.value[0].warehouseName;
      }
    }
  } finally {
    configLoading.value = false;
  }
}

async function searchCustomers(keyword = "") {
  customerLoading.value = true;
  try {
    const res = await http.get<any, any>("/org/search", {
      params: { keyword, limit: 50 }
    });
    if (res.code === 200) {
      customerOptions.value = res.data || [];
    }
  } finally {
    customerLoading.value = false;
  }
}

async function fetchGoods(keyword = ""): Promise<GoodsRecord[]> {
  const res = await http.get<any, any>("/goods/search", {
    params: { keyword, limit: 50 }
  });
  if (res.code === 200) {
    return res.data || [];
  }
  return [];
}

async function searchRowGoods(row: OrderLineRow, keyword: string) {
  row.goodsSearchOptions = await fetchGoods(keyword);
}

function onCustomerChange(custCode: string) {
  markFormDirty();
  const found = customerOptions.value.find(c => c.code === custCode);
  form.soldToCustName = found ? found.name : "";
}

function onHeaderWarehouseChange(whCode: string) {
  markFormDirty();
  const found = warehouseOptions.value.find(w => w.warehouseCode === whCode);
  form.warehouseName = found ? found.warehouseName : "";
  // 为尚未指定仓库的明细行自动补全默认仓库
  rows.value.forEach(row => {
    if (!row.warehouseCode) {
      row.warehouseCode = form.warehouseCode;
      row.warehouseName = form.warehouseName;
    }
  });
}

function onGoodsChange(row: OrderLineRow, productCode: string) {
  markFormDirty();
  const goods =
    row.goodsSearchOptions.find(g => g.code === productCode) ||
    defaultGoodsOptions.value.find(g => g.code === productCode);
  if (!goods) {
    row.productName = "";
    row.productSpecNo = "";
    row.uomOptions = [];
    row.transUomName = "";
    row.price = 0;
    row.amount = 0;
    return;
  }

  row.productCode = goods.code;
  row.productName = goods.name || "";
  row.productSpecNo = goods.specNo || "";
  row.baseUomName = goods.baseUomName || "";
  row.baseUomRetailPrice = Number(goods.baseUomRetailPrice || 0);
  row.isMultiUomEnabled = Boolean(goods.isMultiUomEnabled);
  row.auxUomIsFloating = Boolean(goods.auxUomIsFloating);
  row.auxUomName = goods.auxUomName || "";
  row.conversionRate =
    goods.conversionRate !== null && goods.conversionRate !== undefined
      ? Number(goods.conversionRate)
      : null;
  row.taxRate = Number(goods.taxRate || 0);

  // 组装可选单位
  const opts =
    goods.uomOptions && goods.uomOptions.length > 0
      ? goods.uomOptions
      : row.baseUomName
        ? [
            {
              uomName: row.baseUomName,
              base: true,
              floating: false,
              conversionRate: 1,
              retailPrice: row.baseUomRetailPrice
            }
          ]
        : [];
  row.uomOptions = opts;

  // 默认销售单位：多计量优先选 salesUomName（若存在），单计量锁定主单位
  if (
    row.isMultiUomEnabled &&
    goods.salesUomName &&
    opts.some(o => o.uomName === goods.salesUomName)
  ) {
    row.transUomName = goods.salesUomName;
  } else {
    row.transUomName = row.baseUomName || opts[0]?.uomName || "";
  }

  // 仓库：优先货品默认仓，否则继承表头仓库
  if (goods.defaultWarehouseCode) {
    row.warehouseCode = goods.defaultWarehouseCode;
    row.warehouseName =
      goods.defaultWarehouseName || goods.defaultWarehouseCode;
    if (
      !warehouseOptions.value.some(
        w => w.warehouseCode === goods.defaultWarehouseCode
      )
    ) {
      warehouseOptions.value.push({
        warehouseCode: goods.defaultWarehouseCode,
        warehouseName: goods.defaultWarehouseName || goods.defaultWarehouseCode
      });
    }
  } else if (form.warehouseCode) {
    row.warehouseCode = form.warehouseCode;
    row.warehouseName = form.warehouseName;
  }

  row.price = row.isFreeGift ? 0 : computeUnitPrice(row, row.transUomName);
  row.trans2Qty = null;
  recalcRowSecondaryAndAmount(row, false);
}

function onUnitChange(row: OrderLineRow, newUom: string) {
  markFormDirty();
  row.transUomName = newUom;
  if (!row.isFreeGift) {
    row.price = computeUnitPrice(row, newUom);
  }
  row.trans2Qty = null;
  recalcRowSecondaryAndAmount(row, false);
}

function onQtyChange(row: OrderLineRow) {
  markFormDirty();
  recalcRowSecondaryAndAmount(row, false);
}

function onPriceChange(row: OrderLineRow) {
  markFormDirty();
  recalcRowSecondaryAndAmount(row, true);
}

function onFreeGiftChange(row: OrderLineRow) {
  markFormDirty();
  if (row.isFreeGift) {
    row.price = 0;
  } else {
    row.price = computeUnitPrice(row, row.transUomName);
  }
  recalcRowSecondaryAndAmount(row, true);
}

function onRowWarehouseChange(row: OrderLineRow, whCode: string) {
  markFormDirty();
  const found = warehouseOptions.value.find(w => w.warehouseCode === whCode);
  row.warehouseName = found ? found.warehouseName : whCode;
}

function addRow() {
  markFormDirty();
  rows.value.push(createEmptyRow());
}

function removeRow(index: number) {
  markFormDirty();
  if (rows.value.length <= 1) {
    rows.value[0] = createEmptyRow();
    return;
  }
  rows.value.splice(index, 1);
}

function resetAll() {
  markFormDirty();
  form.soldToCustCode = "";
  form.soldToCustName = "";
  form.bizDate = dayjs().format("YYYY-MM-DD");
  form.expectedDeliveryDate = dayjs().format("YYYY-MM-DD");
  form.expenseNoteTypeEnum = "NO_INVOICE";
  form.comments = "";
  rows.value = [createEmptyRow()];
}

function goBackToList() {
  useMultiTagsStoreHook().handleTags("splice", "/task/sale/create");
  router.push("/task/sale");
}

async function handleSubmit() {
  if (!supported.value) {
    return message("当前产品不支持手工创建销售订单（仅好业财可用）", {
      type: "warning"
    });
  }
  if (!form.soldToCustCode) {
    return message("请先选择客户", { type: "warning" });
  }
  if (!form.bizDate) {
    return message("请选择单据日期", { type: "warning" });
  }

  const validRows = rows.value.filter(r => !!r.productCode);
  if (validRows.length === 0) {
    return message("请至少选择一条商品明细", { type: "warning" });
  }

  for (let i = 0; i < validRows.length; i++) {
    const r = validRows[i];
    if (!r.transQty || r.transQty <= 0) {
      return message(`第 ${i + 1} 行货品[${r.productName}]订货数量必须大于0`, {
        type: "warning"
      });
    }
    if (!r.transUomName) {
      return message(`第 ${i + 1} 行货品[${r.productName}]缺少计量单位`, {
        type: "warning"
      });
    }
    if (!r.warehouseCode && !form.warehouseCode) {
      return message(
        `第 ${i + 1} 行货品[${r.productName}]缺少仓库，请在表头或行内选择仓库`,
        { type: "warning" }
      );
    }
  }

  if (!currentRequestId) {
    currentRequestId = generateRequestId();
  }

  const payload = {
    clientRequestId: currentRequestId,
    sourceChannel: "WEB",
    bizDate: form.bizDate,
    expectedDeliveryDate: form.expectedDeliveryDate || form.bizDate,
    soldToCustCode: form.soldToCustCode,
    soldToCustName: form.soldToCustName,
    warehouseCode: form.warehouseCode || undefined,
    warehouseName: form.warehouseName || undefined,
    expenseNoteTypeEnum: form.expenseNoteTypeEnum,
    comments: form.comments,
    items: validRows.map(r => ({
      productCode: r.productCode,
      warehouseCode: r.warehouseCode || form.warehouseCode,
      warehouseName: r.warehouseName || form.warehouseName,
      transUomName: r.transUomName,
      transQty: r.transQty,
      trans2UomName:
        r.isMultiUomEnabled && r.auxUomIsFloating
          ? r.trans2UomName || undefined
          : undefined,
      trans2Qty:
        r.isMultiUomEnabled &&
        r.auxUomIsFloating &&
        r.trans2Qty &&
        r.trans2Qty > 0
          ? r.trans2Qty
          : undefined,
      price: r.isFreeGift ? 0 : r.price,
      isFreeGift: r.isFreeGift ? 1 : 0,
      comments: r.comments
    }))
  };

  submitting.value = true;
  try {
    const res = await http.post<any, any>("/ordersale/create", {
      data: payload
    });
    if (res.code === 200) {
      const orderCode = res.data?.code || "";
      message(
        orderCode ? `销售订单创建成功，单号：${orderCode}` : "销售订单创建成功",
        { type: "success" }
      );
      currentRequestId = null;
      emitter.emit("notifyChange", true);
      goBackToList();
    } else {
      // 业务校验失败时清除请求ID，便于修改后重新提交
      currentRequestId = null;
      message(res.msg || "创建销售订单失败", { type: "error" });
    }
  } catch (err: any) {
    // 网络超时或未知错误保留 currentRequestId，重试可触发后端幂等保护
    message(err?.message || "提交请求异常，可重试以触发防重保护", {
      type: "error"
    });
  } finally {
    submitting.value = false;
  }
}

onMounted(async () => {
  await Promise.all([
    loadCreateConfig(),
    searchCustomers(""),
    fetchGoods("").then(list => {
      defaultGoodsOptions.value = list;
    })
  ]);
  rows.value = [createEmptyRow()];
});
</script>

<template>
  <div v-loading="configLoading" class="p-3">
    <el-card shadow="never">
      <template #header>
        <div class="flex items-center justify-between">
          <div class="flex items-center gap-2">
            <span class="font-bold text-base">新增销售订单</span>
            <el-tag size="small" type="success">好业财</el-tag>
          </div>
          <div class="flex items-center gap-2">
            <el-button size="small" @click="goBackToList">返回列表</el-button>
            <el-button size="small" @click="resetAll">重置</el-button>
            <el-button
              type="primary"
              size="small"
              :loading="submitting"
              :disabled="!supported"
              @click="handleSubmit"
            >
              提交并同步好业财
            </el-button>
          </div>
        </div>
      </template>

      <el-alert
        v-if="!supported"
        title="当前产品账号不支持手工创建销售订单（此功能仅对好业财产品开放）"
        type="warning"
        show-icon
        :closable="false"
        class="mb-4"
      />

      <!-- 表头表单 -->
      <el-form :model="form" label-width="100px" size="small">
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="客户" required>
              <el-select
                v-model="form.soldToCustCode"
                filterable
                remote
                clearable
                reserve-keyword
                placeholder="输入客户名称或编码搜索"
                :remote-method="searchCustomers"
                :loading="customerLoading"
                style="width: 100%"
                @change="onCustomerChange"
              >
                <el-option
                  v-for="cust in customerOptions"
                  :key="cust.code"
                  :label="`${cust.name} (${cust.code})`"
                  :value="cust.code"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="单据日期" required>
              <el-date-picker
                v-model="form.bizDate"
                type="date"
                value-format="YYYY-MM-DD"
                format="YYYY-MM-DD"
                placeholder="选择单据日期"
                style="width: 100%"
                @change="markFormDirty"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="预计交货日期">
              <el-date-picker
                v-model="form.expectedDeliveryDate"
                type="date"
                value-format="YYYY-MM-DD"
                format="YYYY-MM-DD"
                placeholder="选择预计交货日期"
                style="width: 100%"
                @change="markFormDirty"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="默认仓库">
              <el-select
                v-model="form.warehouseCode"
                filterable
                clearable
                placeholder="选择默认仓库"
                style="width: 100%"
                @change="onHeaderWarehouseChange"
              >
                <el-option
                  v-for="wh in warehouseOptions"
                  :key="wh.warehouseCode"
                  :label="`${wh.warehouseName} (${wh.warehouseCode})`"
                  :value="wh.warehouseCode"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="票据类型">
              <el-select
                v-model="form.expenseNoteTypeEnum"
                style="width: 100%"
                @change="markFormDirty"
              >
                <el-option
                  v-for="opt in noteTypeOptions"
                  :key="opt.value"
                  :label="opt.label"
                  :value="opt.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="备注">
              <el-input
                v-model="form.comments"
                placeholder="请输入订单备注"
                clearable
                @input="markFormDirty"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <!-- 明细操作栏 -->
      <div class="flex items-center justify-between mt-3 mb-2">
        <div class="font-medium text-sm">
          商品明细
          <span class="text-gray-400 text-xs ml-2">
            多计量货品可切换主/辅单位，价格将依据换算比例自动重算
          </span>
        </div>
        <el-button
          type="primary"
          plain
          size="small"
          :disabled="!supported"
          @click="addRow"
        >
          + 添加货品行
        </el-button>
      </div>

      <!-- 明细表格 -->
      <el-table :data="rows" border size="small" style="width: 100%">
        <el-table-column type="index" label="#" width="46" align="center" />

        <el-table-column label="货品" min-width="230">
          <template #default="{ row }">
            <el-select
              v-model="row.productCode"
              filterable
              remote
              clearable
              reserve-keyword
              size="small"
              placeholder="输入名称/编码搜索"
              :remote-method="kw => searchRowGoods(row, kw)"
              style="width: 100%"
              @change="val => onGoodsChange(row, val)"
            >
              <el-option
                v-for="g in row.goodsSearchOptions"
                :key="g.code"
                :label="`${g.name} (${g.code})${g.isMultiUomEnabled ? ' [多计量]' : ''}`"
                :value="g.code"
              />
            </el-select>
          </template>
        </el-table-column>

        <el-table-column label="规格" width="100" show-overflow-tooltip>
          <template #default="{ row }">
            <span>{{ row.productSpecNo || "-" }}</span>
          </template>
        </el-table-column>

        <el-table-column label="计量单位" width="180">
          <template #default="{ row }">
            <el-select
              v-if="row.isMultiUomEnabled && row.uomOptions.length > 1"
              v-model="row.transUomName"
              size="small"
              style="width: 100%"
              @change="val => onUnitChange(row, val)"
            >
              <el-option
                v-for="opt in row.uomOptions"
                :key="opt.uomName"
                :label="formatUomOptionLabel(row, opt)"
                :value="opt.uomName"
              />
            </el-select>
            <span v-else>{{ row.transUomName || "-" }}</span>
          </template>
        </el-table-column>

        <el-table-column label="订货数量" width="130" align="center">
          <template #default="{ row }">
            <el-input-number
              v-model="row.transQty"
              :min="0.001"
              :precision="3"
              :controls="false"
              size="small"
              style="width: 100%"
              @change="() => onQtyChange(row)"
            />
          </template>
        </el-table-column>

        <el-table-column label="辅助换算" width="155" align="center">
          <template #default="{ row }">
            <template v-if="row.isMultiUomEnabled && row.trans2UomName">
              <div
                v-if="row.auxUomIsFloating"
                class="flex items-center gap-1 justify-center"
              >
                <el-input-number
                  v-model="row.trans2Qty"
                  :min="0"
                  :precision="3"
                  :controls="false"
                  size="small"
                  style="width: 90px"
                  placeholder="浮动量"
                  @change="markFormDirty"
                />
                <span class="text-xs text-gray-500">{{
                  row.trans2UomName
                }}</span>
              </div>
              <span v-else class="text-xs text-gray-500">
                ≈ {{ row.trans2Qty ?? "-" }} {{ row.trans2UomName }}
              </span>
            </template>
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>

        <el-table-column label="单价(含税)" width="125" align="center">
          <template #default="{ row }">
            <el-input-number
              v-model="row.price"
              :min="0"
              :precision="2"
              :controls="false"
              :disabled="row.isFreeGift"
              size="small"
              style="width: 100%"
              @change="() => onPriceChange(row)"
            />
          </template>
        </el-table-column>

        <el-table-column label="金额" width="105" align="right">
          <template #default="{ row }">
            <span class="font-medium">{{
              Number(row.amount || 0).toFixed(2)
            }}</span>
          </template>
        </el-table-column>

        <el-table-column label="仓库" width="150">
          <template #default="{ row }">
            <el-select
              v-model="row.warehouseCode"
              filterable
              clearable
              size="small"
              placeholder="选择仓库"
              style="width: 100%"
              @change="val => onRowWarehouseChange(row, val)"
            >
              <el-option
                v-for="wh in warehouseOptions"
                :key="wh.warehouseCode"
                :label="wh.warehouseName"
                :value="wh.warehouseCode"
              />
            </el-select>
          </template>
        </el-table-column>

        <el-table-column label="赠品" width="60" align="center">
          <template #default="{ row }">
            <el-checkbox
              v-model="row.isFreeGift"
              @change="() => onFreeGiftChange(row)"
            />
          </template>
        </el-table-column>

        <el-table-column label="备注" min-width="120">
          <template #default="{ row }">
            <el-input
              v-model="row.comments"
              size="small"
              placeholder="行备注"
              @input="markFormDirty"
            />
          </template>
        </el-table-column>

        <el-table-column label="操作" width="68" align="center" fixed="right">
          <template #default="{ $index }">
            <el-button
              type="danger"
              link
              size="small"
              @click="removeRow($index)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 底部汇总 -->
      <div class="flex items-center justify-end gap-6 mt-4 pt-3 border-t">
        <div class="text-sm">
          品种数：<span class="font-bold">{{ totalItemCount }}</span>
        </div>
        <div class="text-sm">
          订单总金额：<span class="font-bold text-red-500 text-base">
            ¥ {{ totalAmount }}
          </span>
        </div>
      </div>
    </el-card>
  </div>
</template>
