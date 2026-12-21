<script setup lang="ts">
import { useHook } from "./hook/salehook";
// import Plus from "@iconify-icons/ep/plus";
import Plus from "~icons/ep/plus";

import { PureTableBar } from "@/components/RePureTableBar";
import Preinput from "@/components/preinput.vue";
import { useRenderIcon } from "@/components/ReIcon/src/hooks";
defineOptions({
  name: "SaleOrder"
});

const {
  order,
  loading,
  submitting,
  isEdit,
  list_items,
  list_customer,
  list_warehouse,
  onSearch,
  onAdd,
  submitOrder,
  columns
} = useHook();

const remove = index => {
  list_items.value.splice(index, 1);
};
const disabledBeforeToday = time => {
  const today = new Date();
  today.setHours(0, 0, 0, 0); // 清除时间部分，只比较日期
  return time.getTime() < today.getTime();
};
const selectCustomer = code => {
  const customer = list_customer.value.find(item => item.code == code);
  order.value.soldToCustName = customer.name;
  order.value.soldToCustCode = customer.code;
};
const selectWarehouse = code => {
  const customer = list_warehouse.value.find(item => item.code == code);
  order.value.warehouseName = customer.name;
  order.value.warehouseCode = customer.code;
};
// const onAdd = () => {
//   list_items.value.push({
//     _rid: Date.now() + Math.random(),
//     transQty: 0,
//     amount: 0
//   });
// };
</script>

<template>
  <div>
    <div class="bg-white">
      <div class="pl-5 flex items-center pt-[8px]">
        <span class="h-[14px] w-[4px] bg-blue-500 inline-block mr-[4px]" />
        <span class="text-blue-500 font-bold">单据信息</span>
      </div>
      <div class="grid grid-cols-4 text-[13px] ml-[8px] p-4 gap-y-4">
        <Preinput v-model="order.code" :edited="false" title="订单编码:" />
        <Preinput v-model="order.bizDate" :edited="false" title="单据日期:" />
        <Preinput v-model="order.sum" :edited="false" title="订单金额:" />
        <div
          style="
            width: 220px;
            display: flex;
            flex-wrap: nowrap;
            overflow: hidden;
          "
        >
          <span style="font-family: monospace; color: red; margin-right: 4px"
            >*</span
          >
          <span>客户名称:</span>
          <el-select
            v-model="order.soldToCustCode"
            clearable
            filterable
            placeholder=""
            size="small"
            style="border-bottom: 2px solid gray; flex: 1; margin-left: 8px"
            @change="selectCustomer"
          >
            <el-option
              v-for="customer in list_customer"
              :key="customer.id"
              :label="customer.name"
              :value="customer.code"
            />
          </el-select>
        </div>

        <div
          style="
            width: 220px;
            display: flex;
            flex-wrap: nowrap;
            overflow: hidden;
          "
        >
          <span style="font-family: monospace; color: red; margin-right: 4px"
            >*</span
          >
          <span>仓库名称:</span>
          <el-select
            v-model="order.warehouseCode"
            clearable
            filterable
            placeholder=""
            size="small"
            style="border-bottom: 2px solid gray; flex: 1; margin-left: 8px"
            @change="selectWarehouse"
          >
            <el-option
              v-for="warehouse in list_warehouse"
              :key="warehouse.id"
              :label="warehouse.name"
              :value="warehouse.code"
            />
          </el-select>
        </div>
        <div
          style="
            width: 220px;
            display: flex;
            flex-wrap: nowrap;
            overflow: hidden;
          "
        >
          <span style="font-family: monospace; color: red; margin-right: 4px"
            >*</span
          >
          <span>交付日期:</span>
          <el-date-picker
            v-model="order.expectedDeliveryDate"
            style="border-bottom: 2px solid gray; flex: 1; margin-left: 8px"
            :disabled-date="disabledBeforeToday"
            type="date"
            size="small"
          />
        </div>
        <Preinput
          v-model="order.comments"
          title="备注:"
          :showIcon="false"
          :width="500"
        />
      </div>

      <div class="h-[1px] bg-blue-400" />

      <PureTableBar :columns="columns" title="销售列表" @refresh="onSearch">
        <template #title>
          <div class="font-bold">
            <span
              class="text-blue-500 border-b-blue-500 border-b-2 pb-[4px] mr-4"
              >销售列表</span
            >
            <el-button
              type="primary"
              size="small"
              :icon="useRenderIcon(Plus)"
              @click="onAdd"
            >
              增加行
            </el-button>
          </div>
        </template>
        <template #buttons>
          <el-button
            type="primary"
            size="small"
            plain
            :loading="submitting"
            @click="submitOrder"
            >{{ isEdit ? "保存" : "提交" }}</el-button
          >
        </template>
        <template v-slot="{ dynamicColumns }">
          <pure-table
            ref="tableRef"
            :border="true"
            adaptive
            :columns="dynamicColumns"
            showOverflowTooltip
            align-whole="center"
            :loading="loading"
            row-key="_rid"
            size="small"
            :data="list_items"
            :header-cell-style="{
              background: 'var(--el-table-row-hover-bg-color)',
              color: 'var(--el-text-color-primary)'
            }"
          >
            <template #operation="{ index }">
              <el-button
                plain
                link
                size="small"
                type="primary"
                @click="remove(index)"
                >移除</el-button
              >
            </template>
          </pure-table>
        </template>
      </PureTableBar>
    </div>
  </div>
</template>

<style scoped lang="scss">
:deep(.el-select__wrapper) {
  box-shadow: none;
  line-height: normal;
  min-height: 0;
  padding: 0;
}
:deep(.el-select__placeholder) {
  color: black !important;
  font-size: 13px;
}
:deep(.el-table th.el-table__cell) {
  background-color: transparent;
}
:deep(.el-input__prefix) {
  display: none;
}
:deep(.el-input__wrapper) {
  box-shadow: none;
  font-size: 13px !important;
}
:deep(.el-input__inner) {
  color: black !important;
  box-shadow: none !important;
}
:deep(.el-table td.el-table__cell div) {
  box-shadow: none;
}
:deep(.el-table) {
  --el-table-row-hover-bg-color: transparent !important;
}
:deep(.el-popper) {
  display: none;
}
:deep(.el-table .success-row) {
  --el-table-tr-bg-color: var(--el-color-success-light-9);
}
:deep(.el-cascader:not(.is-disabled):hover .el-input__wrapper) {
  box-shadow: none;
}
:deep(.el-select__wrapper.is-hovering:not(.is-focused)) {
  box-shadow: none;
}
</style>
