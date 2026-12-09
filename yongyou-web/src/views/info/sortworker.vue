<script setup lang="ts">
import { PureTableBar } from "@/components/RePureTableBar";
import { useWorkerHook } from "./workerhook";
import { ref } from "vue";
defineOptions({
  name: "SortWorker"
});
const { list_data, loading, columns, pagination, onSearch, openDialog } =
  useWorkerHook();
const ref_table = ref();
function onSizeChange(val) {
  pagination.pageSize = val;

  onSearch();
}

const onCurrentChange = val => {
  pagination.currentPage = val;
  onSearch();
};
</script>

<template>
  <div>
    <PureTableBar :columns="columns" title="" @refresh="onSearch">
      <template #buttons>
        <el-button type="primary" size="small" plain @click="openDialog()"
          >新增</el-button
        >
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
          :columns="dynamicColumns"
          :header-cell-style="{
            background: 'var(--el-table-row-hover-bg-color)',
            color: 'var(--el-text-color-primary)'
          }"
          :pagination="pagination"
          :paginationSmall="true"
          @page-size-change="onSizeChange"
          @page-current-change="onCurrentChange"
        >
          <template #operation="{ row }">
            <el-button
              type="primary"
              link
              size="small"
              @click="openDialog('编辑', row)"
              >编辑</el-button
            >
          </template>
        </pure-table>
      </template>
    </PureTableBar>
  </div>
</template>

<style scoped lang="scss"></style>
