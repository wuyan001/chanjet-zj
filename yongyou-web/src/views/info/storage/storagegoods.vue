<script setup lang="ts">
import { ref } from "vue";
import { PureTableBar } from "@/components/RePureTableBar";
import { useHook } from "./hooks/storagehook";
defineOptions({
  name: "StorageGoods"
});
const { columns, onSearch, loading, list_data, pagination } = useHook();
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
    <PureTableBar title="" :columns="columns" @refresh="onSearch">
      <template #buttons />
      <template v-slot="{ dynamicColumns }">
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
        />
      </template>
    </PureTableBar>
  </div>
</template>

<style scoped lang="scss"></style>
