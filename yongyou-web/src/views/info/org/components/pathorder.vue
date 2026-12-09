<script setup lang="ts">
import { PureTableBar } from "@/components/RePureTableBar";
import { onMounted, ref, reactive } from "vue";
import { http } from "@/utils/http";
import { message } from "@/utils/message";
import { FormRules } from "element-plus";
import { PaginationProps } from "@pureadmin/table";
import dayjs from "dayjs";

import { useDetail } from "@/utils/routerskip";

const { toDetail } = useDetail();
const loading = ref(false);
const ref_table = ref();
const list_data = ref([]);
const codehidden = ref(false);
const columns: TableColumnList = [
  {
    type: "index",
    width: 80,
    label: "序号"
  },
  {
    prop: "pathName",
    label: "所属线路",
    width: 240
  },
  {
    prop: "soldToCustName",
    label: "客户名称",
    width: 320
  },
  {
    prop: "code",
    label: "订单号",
    width: 140,
    hide: codehidden.value
  },
  {
    prop: "count",
    label: "货品数",
    width: 80
  },
  {
    prop: "netAmountWithTax",
    label: "订单金额",
    width: 140
  },
  {
    label: "分拣状态",
    width: 80,
    formatter: row => {
      if (row.finishCount == 0) {
        return "未开始";
      } else if (row.finishCount > 0 && row.finishCount < row.count) {
        return "分拣中";
      } else if (row.finishCount == row.count) {
        return "已分拣";
      }
    }
  },

  {
    label: "操作",
    width: 120,
    fixed: "right",
    slot: "operation"
  }
];
const pagination = reactive<PaginationProps>({
  total: 0,
  pageSize: 100,
  pageSizes: [100, 200, 300, 400],
  currentPage: 1,
  size: "small"
});

function onSizeChange(val) {
  pagination.pageSize = val;
  onSearch();
}

const ref_tablebar = ref();
const onCurrentChange = val => {
  pagination.currentPage = val;
  onSearch();
};
onMounted(() => {
  onSearch();
});
const today = dayjs().format("YYYY-MM-DD");
const form = reactive({
  date: today,
  pathname: "",
  custname: ""
});
const onSearch = async () => {
  loading.value = true;
  const { data } = await http.get<any, any>("/path/listPathOrders", {
    params: {
      currentPage: pagination.currentPage,
      pageSize: pagination.pageSize,
      date: form.date,
      pathName: form.pathname,
      custName: form.custname,
      combinSolde: combinSolde.value == 1
    }
  });
  pagination.total = data.total;
  pagination.pageSize = data.size;
  list_data.value = data.records;
  loading.value = false;
};

const ref_from = ref();
const resetForm = formRef => {
  if (!formRef) return;
  formRef.resetFields();
  pagination.currentPage = 1;
  onSearch();
};
const gotoDetail = row => {
  //跳转到详单
  //"/task/salecomponets/orderitem/:orderId",
  toDetail(
    { orderId: row.id },
    "params",
    "OrderItem",
    "/task/saleitem/:orderId",
    "单据"
  );
};
const combinSolde = ref(0);
</script>

<template>
  <div>
    <PureTableBar
      ref="ref_tablebar"
      :columns="columns"
      title=""
      @refresh="onSearch"
    >
      <template #buttons>
        <el-form ref="ref_from" :model="form" inline style="margin-right: 8px">
          <el-form-item>
            <el-input
              v-model="form.pathname"
              size="small"
              clearable
              placeholder="请输入路线名称"
            />
          </el-form-item>
          <el-form-item>
            <el-input
              v-model="form.custname"
              size="small"
              clearable
              placeholder="请输入客户名称"
            />
          </el-form-item>
          <el-form-item>
            <el-select v-model="combinSolde" style="width: 180px" size="small">
              <el-option key="0" label="不合并单据" :value="0" />
              <el-option key="1" label="依客户合并单据" :value="1" />
            </el-select>
          </el-form-item>
          <el-form-item prop="date">
            <span style="font-size: 13px">日期:&ensp;&ensp;</span>
            <el-date-picker
              v-model="form.date"
              style="width: 220px"
              value-format="YYYY-MM-DD"
              format="YYYY-MM-DD"
              type="date"
              size="small"
              :clearable="false"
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
      </template>
      <template v-slot="{ size, dynamicColumns }">
        <!--        :row-style="{height:'60px'}"-->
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
            <el-button link size="small" type="primary" @click="gotoDetail(row)"
              >详情</el-button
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
