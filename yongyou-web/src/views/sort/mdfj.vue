<script setup lang="ts">
import { PureTableBar } from "@/components/RePureTableBar";
import { useHook } from "./hooks/mdhooks";
import { useDetail } from "@/utils/routerskip";
import { onUnmounted, ref } from "vue";
import { emitter } from "@/utils/mitt";

defineOptions({
  name: "MdFj"
});

const { columns, onSearch, loading, list_data, pagination, form } = useHook();
const { toDetail } = useDetail();

const ref_table = ref();
const ref_from = ref();
const resetForm = formRef => {
  if (!formRef) return;
  formRef.resetFields();
  pagination.currentPage = 1;
  onSearch();
};
emitter.on("notifyChange", change => {
  console.log("收到信息了:" + change);
  onSearch();
});
onUnmounted(() => {
  emitter.off("notifyChange");
});
const gotoDetail = row => {
  toDetail(
    // {productCode:row.productCode,dateRange:form.date},
    { list_item_ids: row.list_item_ids, dateRange: form.date },
    "query",
    "MdItem",
    "/sort/mditem",
    "单据"
  );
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
            <el-form-item prop="date">
              <span style="font-size: 13px">日期:&ensp;&ensp;</span>
              <el-date-picker
                v-model="form.date"
                style="width: 220px"
                value-format="YYYY-MM-DD"
                format="YYYY-MM-DD"
                type="daterange"
                range-separator="至"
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
          :columns="dynamicColumns"
          :header-cell-style="{
            background: 'var(--el-table-row-hover-bg-color)',
            color: 'var(--el-text-color-primary)'
          }"
        >
          <template #operation="{ row }">
            <el-button type="primary" link size="small" @click="gotoDetail(row)"
              >查看</el-button
            >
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
