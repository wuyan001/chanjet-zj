<script setup lang="ts">
import { PureTableBar } from "@/components/RePureTableBar";
import { onMounted, ref } from "vue";
import { http } from "@/utils/http";
import { useDetail } from "@/utils/routerskip";
import { UserType } from "@/config/common";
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
    prop: "nickname",
    width: "200px",
    showOverflowTooltip: true
  },
  {
    label: "企业类型",
    prop: "type",
    width: "100",
    formatter: (row, column) => {
      if (row.type === UserType.HYC) {
        return "好业财";
      } else if (row.type === UserType.TPLUS) {
        return "TPLUS";
      }
    }
  },

  {
    label: "用友账号",
    prop: "yyAccount"
  },
  {
    label: "用友密码",
    prop: "yyPassword",
    showOverflowTooltip: true
  },
  {
    label: "appKey",
    prop: "appkey"
  },
  {
    label: "端口号",
    prop: "port"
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
    label: "appSecret",
    prop: "appSecret",
    width: "200px",
    showOverflowTooltip: true
  },
  {
    label: "certificate",
    prop: "certificate",
    width: "200px",
    showOverflowTooltip: true
  },
  {
    label: "账套Id",
    prop: "bookid",
    showOverflowTooltip: true
  },
  {
    label: "操作",
    slot: "operation",
    fixed: "right"
  }
];
const gotoDetail = row => {
  toDetail(
    { adminId: row.id || -1 },
    "params",
    "HycInfoEdit",
    "/sys/hycedit/:adminId",
    "账号编辑"
  );
};
</script>

<template>
  <div>
    <PureTableBar title="" :columns="columns" @refresh="onSearch">
      <template #buttons>
        <el-button type="primary" @click="gotoDetail({})">新增</el-button>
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
