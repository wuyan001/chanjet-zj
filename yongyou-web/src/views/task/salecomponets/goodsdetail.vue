<script setup lang="ts">
import { PureTableBar } from "@/components/RePureTableBar";
import { useGoodsDetailHook } from "./hooks/goodsdetailhook";
import { h, ref } from "vue";
import { message } from "@/utils/message";
import { useDetail } from "@/utils/routerskip";
defineOptions({
  name: "GoodsDetail"
});
const { toDetail } = useDetail();
const ref_from = ref();
const { columns, loading, onSearch, form, list_data } = useGoodsDetailHook();

const resetForm = formRef => {
  if (!formRef) return;
  formRef.resetFields();
  onSearch();
};
const list_select = ref([]);
const handleSelectionChange = val => {
  list_select.value = val;
};
const printList = () => {
  if (list_select.value.length == 0) {
    return message("请选择一条数据", { type: "warning" });
  }

  const list_item_ids = list_select.value.map(item => item.id).join(",");
  toDetail(
    { orderIds: -1, itemIds: list_item_ids },
    "params",
    "OrderSalePrinter",
    "/printer/ordersale/:orderIds/:itemIds",
    "打印"
  );
};
const getSummaries = param => {
  const { columns, data } = param;
  const sums = [];
  columns.forEach((column, index) => {
    if (index === 1) {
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
        <div class="flex items-center">
          <el-form
            ref="ref_from"
            :model="form"
            inline
            style="margin-right: 8px"
          >
            <el-form-item prop="customerName">
              <span style="font-size: 13px">客户名称:&ensp;&ensp;</span>
              <el-input
                v-model="form.customerName"
                style="width: 220px"
                placeholder="请输入客户名称"
                size="small"
              />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" size="small" plain @click="onSearch"
                >搜索</el-button
              >
              <el-button plain size="small" @click="resetForm(ref_from)">
                重置</el-button
              >

              <el-button type="primary" plain size="small" @click="printList">
                批量打印
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </template>

      <template v-slot="{ size, dynamicColumns }">
        <pure-table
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
          @selection-change="handleSelectionChange"
        >
          <template #operation="{ row }">
            <el-button type="primary" link size="small">删除</el-button>
          </template>
        </pure-table>
      </template>
    </PureTableBar>
  </div>
</template>

<style scoped lang="scss">
:deep(.el-form-item) {
  margin-bottom: 0;
}
</style>
