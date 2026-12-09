<script setup lang="ts">
import { PureTableBar } from "@/components/RePureTableBar";
import { useOrderItemHook } from "./hooks/orderitemhook";
import { ref, h } from "vue";
// import EditPen from "~icons/ep/edit-pen";
import SearchIcon from "~icons/ri/search-line";

defineOptions({
  name: "OrderItem"
});
const { loading, columns, onSearch, list_data } = useOrderItemHook();
const ref_table = ref();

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
      <template v-slot="{ size, dynamicColumns }">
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
          <template #operation="{ row }" />
        </pure-table>
      </template>
    </PureTableBar>
  </div>
</template>

<style scoped lang="scss"></style>
