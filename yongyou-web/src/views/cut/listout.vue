<script setup lang="ts">
import { PureTableBar } from "@/components/RePureTableBar";
import { useHook } from "./hooks/otheroutHook";
import { ref } from "vue";
import { useDetail } from "@/utils/routerskip";

defineOptions({
  name: "OtherOut"
});

const { columns, onSearch, loading, list_data, pagination, form, syncOrder } =
  useHook();

const ref_table = ref();

const ref_from = ref();
const resetForm = formRef => {
  if (!formRef) return;
  formRef.resetFields();
  pagination.currentPage = 1;
  onSearch();
};

function onSizeChange(val) {
  pagination.pageSize = val;
  onSearch();
}

const onCurrentChange = val => {
  pagination.currentPage = val;
  onSearch();
};
const list_select = ref([]);
const handleSelectionChange = val => {
  list_select.value = val;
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
            <el-form-item prop="productName">
              <span style="font-size: 13px">商品名称:&ensp;&ensp;</span>
              <el-input
                v-model="form.productName"
                style="width: 140px"
                placeholder="请输入商品名称"
                clearable
                size="small"
              />
            </el-form-item>
            <el-form-item prop="soldToCustName">
              <span style="font-size: 13px">客户名称:&ensp;&ensp;</span>
              <el-input
                v-model="form.soldToCustName"
                style="width: 140px"
                placeholder="请输入客户名称"
                clearable
                size="small"
              />
            </el-form-item>
            <el-form-item prop="orderCode">
              <span style="font-size: 13px">销售订单编号:&ensp;&ensp;</span>
              <el-input
                v-model="form.orderSaleCode"
                style="width: 140px"
                placeholder="请输入订单编码"
                clearable
                size="small"
              />
            </el-form-item>

            <el-form-item prop="date">
              <span style="font-size: 13px">日期:&ensp;&ensp;</span>
              <el-date-picker
                v-model="form.date"
                style="width: 200px"
                value-format="YYYY-MM-DD"
                format="YYYY-MM-DD"
                type="date"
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
              <el-button
                type="primary"
                plain
                size="small"
                @click="syncOrder(list_select)"
              >
                生成其他出库单</el-button
              >
            </el-form-item>
          </el-form>
        </div>
      </template>
      <template v-slot="{ size, dynamicColumns }">
        <pure-table
          :ref="ref_table"
          :border="true"
          adaptive
          align-whole="center"
          row-key="id"
          size="small"
          :loading="loading"
          highlight-current-row
          :data="list_data"
          :pagination="pagination"
          :paginationSmall="true"
          :columns="dynamicColumns"
          :header-cell-style="{
            background: 'var(--el-table-row-hover-bg-color)',
            color: 'var(--el-text-color-primary)'
          }"
          @page-size-change="onSizeChange"
          @page-current-change="onCurrentChange"
          @selection-change="handleSelectionChange"
        >
          <template #operation="{ row }">
            <el-button type="primary" link size="small">关联</el-button>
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
