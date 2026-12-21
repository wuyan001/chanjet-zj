<script setup lang="ts">
import { PureTableBar } from "@/components/RePureTableBar";
import { computed, onMounted, ref } from "vue";
import { http } from "@/utils/http";
import { useHook } from "./hooks/goodshook";
defineOptions({
  name: "GoodsList"
});
const { list_data, loading, columns, pagination, onSearch, onSearch2 } =
  useHook();
const ref_table = ref();
function onSizeChange(val) {
  pagination.pageSize = val;
  onSearch();
}

const onCurrentChange = val => {
  pagination.currentPage = val;
  onSearch();
};

/** 可同步商品的类别(系统设置中配置, 逗号分隔字符串) */
const needGoodsTypes = ref("");
const syncCategoryList = computed(() =>
  needGoodsTypes.value
    .split(/[，,]/)
    .map(item => item.trim())
    .filter(item => item !== "")
);
const getNeedGoodsTypes = () => {
  http.get<any, any>("/systemSetting/getSystemSetting").then(res => {
    if (res.code == 200) {
      needGoodsTypes.value = res.data?.needGoodsTypes ?? "";
    }
  });
};
onMounted(() => {
  getNeedGoodsTypes();
});
</script>

<template>
  <div>
    <PureTableBar :columns="columns" title="" @refresh="onSearch">
      <template #title>
        <div class="sync-category-tip">
          <span class="sync-category-label">可同步商品的类别：</span>
          <template v-if="syncCategoryList.length">
            <el-tag
              v-for="(item, index) in syncCategoryList"
              :key="`${item}-${index}`"
              class="sync-category-tag"
              size="small"
              effect="light"
            >
              {{ item }}
            </el-tag>
          </template>
          <span v-else class="sync-category-empty">未配置</span>
        </div>
      </template>
      <template #buttons>
        <el-button type="primary" size="small" plain @click="onSearch2"
          >档案同步</el-button
        >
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
        />
      </template>
    </PureTableBar>
  </div>
</template>

<style scoped lang="scss">
.sync-category-tip {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #606266;

  .sync-category-label {
    flex-shrink: 0;
  }

  .sync-category-tag {
    margin: 0;
  }

  .sync-category-empty {
    color: #909399;
  }
}
</style>
