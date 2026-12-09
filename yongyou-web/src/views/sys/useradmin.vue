<script setup lang="ts">
import { PureTableBar } from "@/components/RePureTableBar";
import { onMounted, ref } from "vue";
import { http } from "@/utils/http";
import { useDetail } from "@/utils/routerskip";

defineOptions({
  name: "UserAdmin"
});

const loading = ref(false);
const list_data = ref([]);
const { toDetail } = useDetail();
onMounted(() => {
  onSearch();
});
const onSearch = async () => {
  loading.value = true;
  const { data } = await http.get<any, any>("/lans/listAdmins");
  list_data.value = data;
  loading.value = false;
};
const columns: TableColumnList = [
  {
    label: "企业名称",
    prop: "orgFullName",
    showOverflowTooltip: true
  },
  {
    label: "企业类型",
    prop: "appName2",
    width: "100"
  },
  {
    label: "系统账号",
    prop: "username"
  },
  {
    label: "系统密码",
    prop: "password"
  },
  {
    label: "分拣员数量",
    prop: "sorterCount"
  },
  {
    label: "司机数量",
    prop: "driverCount"
  },
  {
    label: "单据类型",
    formatter: row => {
      if (row.orderTransType === 1) {
        return "销售单 - 销售出库单";
      } else if (row.orderTransType === 2) {
        return "销售单 -> 销货单";
      }
    }
  },
  {
    label: "创建时间",
    prop: "createTime"
  },
  {
    label: "操作",
    slot: "operation",
    width: 100,
    fixed: "right"
  }
];
const gotoDetail = row => {
  toDetail(
    { adminId: row.id || -1 },
    "params",
    "AdminInfo",
    "/sys/admin/:adminId",
    row.orgFullName
  );
};
</script>

<template>
  <div>
    <PureTableBar title="" :columns="columns" @refresh="onSearch">
      <template #buttons>
        <el-button
          type="primary"
          size="small"
          :disabled="true"
          @click="gotoDetail({})"
          >新增</el-button
        >
      </template>
      <template v-slot="{ size, dynamicColumns }">
        <pure-table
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

<style scoped lang="scss"></style>
