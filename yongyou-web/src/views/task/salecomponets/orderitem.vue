<script setup lang="ts">
import { PureTableBar } from "@/components/RePureTableBar";
import { useOrderItemHook } from "./hooks/orderitemhook";
import { message } from "@/utils/message";
import ItemEditDialog from "./components/item-edit-dialog.vue";
import ItemLotDialog from "./components/item-lot-dialog.vue";
import { ref, h } from "vue";
// import EditPen from "~icons/ep/edit-pen";
import SearchIcon from "~icons/ri/search-line";

defineOptions({
  name: "OrderItem"
});
const { loading, columns, onSearch, list_data, order } = useOrderItemHook();
const ref_table = ref();

const editDialogVisible = ref(false);
const lotDialogVisible = ref(false);
const currentRow = ref<Record<string, any>>({});

// 已同步畅捷通订单不允许编辑
const canEdit = (row: any) => !!row && !order.value?.synced;

const onEdit = (row: any) => {
  if (order.value?.synced) {
    message("订单已同步畅捷通，禁止编辑", { type: "warning" });
    return;
  }
  currentRow.value = row;
  if (row.lotCtrl) {
    lotDialogVisible.value = true;
  } else {
    editDialogVisible.value = true;
  }
};

const onEditSuccess = () => {
  onSearch();
};

const getSummaries = param => {
  const { columns, data } = param;
  const sums = [];
  columns.forEach((column, index) => {
    if (index === 0) {
      sums[index] = h("span", { style: { color: "red" } }, "合计");
      return;
    }
    // console.log(column.property);
    if (
      column.property === "actualQuantity" ||
      column.property === "actualWeight"
    ) {
      const values = data.map(item => Number(item[column.property] || "0"));

      // const values = data.map(item => {
      //   if (item.isWeigh) {
      //     return Number(item.actualWeight || "0");
      //   } else {
      //     return Number(item.actualQuantity || "0");
      //   }
      // });

      const total = values.reduce((prev, curr) => {
        const value = Number(curr);
        if (!isNaN(value)) {
          return prev + curr;
        } else {
          return prev;
        }
      }, 0);

      sums[index] = total.toFixed(2);
    }
  });
  return sums;
};
</script>

<template>
  <div>
    <PureTableBar title="" :columns="columns" @refresh="onSearch">
      <template #buttons>
        <!--        <el-text>11111</el-text>-->

        <!--        <IconifyIconOffline :icon="EditPen" />-->
        <!--        <el-text>22222</el-text>-->
        <!--        <IconifyIconOffline-->
        <!--          :icon="SearchIcon"-->
        <!--          class="text-primary w-[24px] h-[24px]"-->
        <!--        />-->
      </template>
      <template #default="{ dynamicColumns }">
        <pure-table
          :ref="ref_table"
          :border="true"
          align-whole="center"
          row-key="id"
          show-summary
          :summary-method="getSummaries"
          size="small"
          :loading="loading"
          highlight-current-row
          :data="list_data"
          :columns="dynamicColumns"
          :header-cell-style="{
            background: 'var(--el-table-row-hover-bg-color)',
            color: 'var(--el-text-color-primary)'
          }"
        >
          <template #operation="{ row }">
            <el-button
              v-if="canEdit(row)"
              type="primary"
              link
              size="small"
              @click="onEdit(row)"
            >
              编辑
            </el-button>
          </template>
        </pure-table>
      </template>
    </PureTableBar>
    <ItemEditDialog
      v-model="editDialogVisible"
      :row="currentRow"
      @success="onEditSuccess"
    />
    <ItemLotDialog
      v-model="lotDialogVisible"
      :row="currentRow"
      @success="onEditSuccess"
    />
  </div>
</template>

<style scoped lang="scss"></style>
