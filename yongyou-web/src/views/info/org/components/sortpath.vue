<script setup lang="ts">
import { PureTableBar } from "@/components/RePureTableBar";
import { onMounted, ref, reactive, nextTick } from "vue";
import { http } from "@/utils/http";
import { message } from "@/utils/message";
import { FormRules } from "element-plus";
import { PaginationProps } from "@pureadmin/table";
import dayjs from "dayjs";

const loading = ref(false);
const ref_table = ref();
const list_data = ref([]);
const dialogVisible = ref(false);
const pathBean = ref({ name: "", ps: "" });
const columns: TableColumnList = [
  {
    type: "index",
    width: 80,
    label: "序号"
  },
  {
    prop: "name",
    label: "名称",
    width: 240
  },
  {
    prop: "countCust",
    label: "下单客户数",
    width: 80
  },
  {
    prop: "countOrders",
    label: "订单数",
    width: 80
  },
  {
    prop: "orderMoney",
    label: "订单金额",
    width: 80
  },
  {
    prop: "sortMoney",
    label: "分拣金额",
    width: 80
  },

  {
    prop: "ps",
    label: "备注",
    width: 240
  },
  {
    prop: "updateTime",
    label: "更新时间",
    width: 240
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
  pageSize: 20,
  currentPage: 1,
  size: "small"
});
function onSizeChange(val) {
  pagination.pageSize = val;
  onSearch();
}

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
  pathname: ""
});
const onSearch = async () => {
  loading.value = true;
  const { data } = await http.get<any, any>("/path/listPaths", {
    params: {
      currentPage: pagination.currentPage,
      pageSize: pagination.pageSize,
      date: form.date,
      pathName: form.pathname
    }
  });
  pagination.total = data.total;
  pagination.pageSize = data.size;
  list_data.value = data.records;
  loading.value = false;
};
const openDialog = async row => {
  pathBean.value = { ...row };
  dialogTitle.value = row.name ? "编辑" : "新增";
  dialogVisible.value = true;
  await nextTick();
  ref_form_dialog.value.clearValidate();
};
const ref_form_dialog = ref();
const confirmDialog = async () => {
  await ref_form_dialog.value.validate(valid => {
    if (valid) {
      loading.value = true;
      http
        .post<any, any>("/path/saveOrUpdate", { data: pathBean.value })
        .then(res => {
          if (res.code == 200) {
            dialogVisible.value = false;
            message(
              `您${dialogTitle.value}了名称为${pathBean.value.name}的这条数据`,
              {
                type: "success"
              }
            );
            onSearch();
          } else {
            message(res.msg, { type: "error" });
          }
        });
    }
  });
};
/** 自定义表单规则校验 */
const formRules = reactive<FormRules>({
  name: [{ required: true, message: "请输入路线名", trigger: "blur" }]
});
const ref_from = ref();
const resetForm = formRef => {
  if (!formRef) return;
  formRef.resetFields();
  pagination.currentPage = 1;
  onSearch();
};
const dialogTitle = ref("新增");
</script>

<template>
  <div>
    <PureTableBar :columns="columns" title="" @refresh="onSearch">
      <template #buttons>
        <el-form
          ref="ref_from"
          :model="form"
          size="small"
          inline
          style="margin-right: 8px"
        >
          <el-form-item label="线路:">
            <el-input
              v-model="form.pathname"
              size="small"
              clearable
              placeholder="请输入路线名称"
            />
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
            <el-button type="primary" size="small" plain @click="openDialog({})"
              >新增</el-button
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
            <el-button type="primary" link size="small" @click="openDialog(row)"
              >编辑</el-button
            >
          </template>
        </pure-table>
      </template>
    </PureTableBar>
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="ref_form_dialog" :model="pathBean" :rules="formRules">
        <el-form-item label="路线名称" prop="name">
          <el-input
            v-model="pathBean.name"
            autocomplete="off"
            clearable
            placeholder="请输入"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="pathBean.ps" autocomplete="off" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDialog">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss"></style>
