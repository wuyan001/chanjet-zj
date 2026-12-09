<script setup lang="ts">
import { PureTableBar } from "@/components/RePureTableBar";
import { useHook } from "./hooks/mditemhook";
import { ref } from "vue";
import { message } from "@/utils/message";
import { ElMessageBox } from "element-plus";
defineOptions({
  name: "MdItem"
});
const { columns, loading, onSearch, list_data } = useHook();
const ref_table = ref();
const list_select = ref([]);
const handleSelectionChange = val => {
  list_select.value = val;
};
const sortList = () => {
  if (list_select.value.length == 0) {
    return message("请选择一条数据", { type: "warning" });
  }
  //已经分拣的---不可再次选择
  const list_error = list_select.value.filter(item => item.finishTime);
  if (list_error.length > 1) {
    return message(list_error[0].productName + "已经分拣的不可再次选择", {
      type: "warning"
    });
  }

  ElMessageBox.confirm(
    "面单分拣会以订货量作为分拣量完成分拣,确认吗？",
    "注意",
    {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning"
    }
  )
    .then(() => {
      onSearch();
    })
    .finally(() => {
      loading.value = false;
    });
};
</script>

<template>
  <div>
    <PureTableBar title="" :columns="columns" @refresh="onSearch">
      <template #buttons>
        <el-button size="small" type="primary" plain @click="sortList"
          >分拣</el-button
        >
        <!--        <el-button size="small" type="primary" plain>打印</el-button>-->
      </template>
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
          :columns="dynamicColumns"
          :header-cell-style="{
            background: 'var(--el-table-row-hover-bg-color)',
            color: 'var(--el-text-color-primary)'
          }"
          @selection-change="handleSelectionChange"
        >
          <template #operation="{ row }">
            <el-button type="primary" link size="small">打印</el-button>
          </template>
        </pure-table>
      </template>
    </PureTableBar>
  </div>
</template>

<style scoped lang="scss"></style>
