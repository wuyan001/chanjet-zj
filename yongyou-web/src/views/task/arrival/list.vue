<script setup lang="ts">
import { PureTableBar } from "@/components/RePureTableBar";
import { ref } from "vue";
import { useDetail } from "@/utils/routerskip";
import { useHook } from "./hooks/arrivalhook";
defineOptions({
  name: "ArrivalList"
});
const { list_data, loading, columns, pagination, onSearch, form } = useHook();
const { toDetail } = useDetail();
const ref_table = ref();
function onSizeChange(val) {
  pagination.pageSize = val;
  onSearch();
}

const onCurrentChange = val => {
  pagination.currentPage = val;
  onSearch();
};
const ref_from = ref();
const resetForm = formRef => {
  if (!formRef) return;
  formRef.resetFields();
  pagination.currentPage = 1;
  onSearch();
};

const gotoDetail = row => {
  toDetail(
    { orderId: row.id },
    "params",
    "ArrivalItem",
    "/task/arrival/item/:orderId",
    "单据"
  );
};
</script>

<template>
  <div>
    <PureTableBar :columns="columns" title="" @refresh="onSearch">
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
                :clearable="false"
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
          :pagination="pagination"
          :paginationSmall="true"
          @page-size-change="onSizeChange"
          @page-current-change="onCurrentChange"
        >
          <template #operation="{ row }">
            <el-button
              type="primary"
              size="small"
              link
              plain
              @click="gotoDetail(row)"
              >查看</el-button
            >
          </template>
        </pure-table>
      </template>
    </PureTableBar>
    <!--    <el-splitter style="height: 500px">-->
    <!--      <el-splitter-panel size="30%">-->
    <!--        <div class="demo-panel">1</div>-->
    <!--      </el-splitter-panel>-->
    <!--      <el-splitter-panel :min="200">-->
    <!--        <div class="demo-panel">2</div>-->
    <!--      </el-splitter-panel>-->
    <!--    </el-splitter>-->
  </div>
</template>

<style scoped lang="scss">
:deep(.el-form-item) {
  margin-bottom: 0;
}
</style>
