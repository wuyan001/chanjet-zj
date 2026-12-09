<script setup lang="ts">
import { PureTableBar } from "@/components/RePureTableBar";
import { onMounted, ref, reactive, h, nextTick } from "vue";
import { http } from "@/utils/http";
import { message } from "@/utils/message";
import { PaginationProps } from "@pureadmin/table";
import MapOrg from "./orgMap.vue";
import { addDialog } from "@/components/ReDialog/index";
import OrgMap from "@/views/info/org/components/orgMap.vue";
import { ElMessageBox, FormRules } from "element-plus";

// defineOptions({
//   name: 'Org'
// })
const loading = ref(false);
const ref_table = ref();
const list_data = ref([]);
/** 自定义表单规则校验 */
const formRules = reactive<FormRules>({
  numberPlate: [{ required: true, message: "请输入车牌号", trigger: "blur" }]
});
const pagination = reactive<PaginationProps>({
  total: 0,
  pageSize: 20,
  currentPage: 1,
  size: "small"
});
const columns: TableColumnList = [
  {
    type: "index",
    width: 80,
    label: "序号"
  },
  {
    prop: "numberPlate",
    label: "车牌号",
    width: 240
  },
  {
    prop: "pathName",
    label: "路线",
    width: 240
  },
  {
    prop: "customerNames",
    label: "客户",
    width: 240,
    showOverflowTooltip: true,
    align: "left",
    formatter: row => {
      if (row.list_customerIds) {
        let count = row.list_customerIds.length;
        return "(" + count + ") " + row.customerNames;
      }
    }
  },
  {
    prop: "driverName",
    label: "司机",
    width: 240
  },
  {
    prop: "ps",
    label: "备注",
    width: 240
  },
  {
    label: "操作",
    slot: "operation",
    width: 120
  }
];
onMounted(() => {
  onSearch();
  onSearchPath();
  onSearchDriver();
});
const list_path = ref([]);
const onSearchPath = async () => {
  const { data } = await http.get<any, any>("/path/list");
  list_path.value = data;
};
const list_driver = ref([]);
const onSearchDriver = async () => {
  const { data } = await http.get<any, any>("/user/listDriver");
  list_driver.value = data;
};
const onSearch = async () => {
  loading.value = true;
  const { data } = await http.get<any, any>("/vehicle/list", {
    params: {
      currentPage: pagination.currentPage,
      pageSize: pagination.pageSize
    }
  });
  pagination.total = data.total;
  pagination.pageSize = data.size;
  data.records.forEach(item => {
    if (item.customerIds) {
      item.list_customerIds = item.customerIds.split(",").map(Number);
    }
  });
  list_data.value = data.records;
  loading.value = false;
};

function onSizeChange(val) {
  pagination.pageSize = val;
  onSearch();
}

const onCurrentChange = val => {
  pagination.currentPage = val;
  onSearch();
};
const ref_from = ref();
const form = reactive({
  orgname: "",
  orgpath: ""
});
const resetForm = formRef => {
  if (!formRef) return;
  formRef.resetFields();
  pagination.currentPage = 1;
  onSearch();
};
const vehicleBean = ref<any>({});
const dialogVisible = ref(false);
const ref_form_dialog = ref();

const openDialog = async row => {
  vehicleBean.value = row || {};
  if (vehicleBean.value.pathId) {
    queryCustomerByPathId(vehicleBean.value.pathId); //请求客户
  }

  dialogVisible.value = true;
  await nextTick();
  ref_form_dialog.value.clearValidate();
};
const confirmDialog = async () => {
  await ref_form_dialog.value.validate(valid => {
    if (valid) {
      ElMessageBox.confirm("此更新会关联单据信息更新,确认更行吗？", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(() => {
        if (vehicleBean.value.list_customerIds) {
          vehicleBean.value.customerIds =
            vehicleBean.value.list_customerIds.join(",");
        }
        loading.value = true;
        http
          .post<any, any>("/vehicle/saveOrUpdate", { data: vehicleBean.value })
          .then(res => {
            if (res.code == 200) {
              dialogVisible.value = false;
              message("更新成功", { type: "success" });
              onSearch();
            } else {
              message(res.msg, { type: "error" });
            }
          });
      });
    }
  });
};
const list_customer = ref([]);
const handlePathChange = selectedPathId => {
  vehicleBean.value.pathId = selectedPathId;
  //客户清空
  vehicleBean.value.list_customerIds = [];
  vehicleBean.value.customerIds = "";
  queryCustomerByPathId(selectedPathId);
};
const queryCustomerByPathId = pathId => {
  if (!pathId) {
    list_customer.value = [];
    return;
  }
  //依据路线请求客户
  http
    .get<any, any>("/org/listByPathId", { params: { pathId: pathId } })
    .then(res => {
      if (res.code == 200) {
        list_customer.value = res.data;
      }
    });
};
</script>

<template>
  <div>
    <PureTableBar :columns="columns" title="" @refresh="onSearch">
      <template #buttons>
        <el-form ref="ref_from" :model="form" inline style="margin-right: 8px">
          <el-form-item prop="orgname">
            <span style="font-size: 13px">单位名称:&ensp;&ensp;</span>
            <el-input
              v-model="form.orgname"
              style="width: 200px"
              size="small"
              class="inline-block"
              autocomplete="off"
              clearable
            />
          </el-form-item>

          <el-form-item prop="orgpath">
            <span style="font-size: 13px">线路:&ensp;&ensp;</span>
            <el-select
              v-model="form.orgpath"
              style="width: 200px"
              placeholder="请选择"
              clearable
              size="small"
            >
              <el-option
                v-for="item in list_path"
                :key="item.id"
                :label="item.name"
                :value="item.name"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="small" plain @click="onSearch"
              >搜索
            </el-button>
            <el-button plain size="small" @click="resetForm(ref_from)">
              重置
            </el-button>
            <el-button type="primary" size="small" @click="openDialog(null)"
              >新增
            </el-button>
          </el-form-item>
        </el-form>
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
            <el-button type="primary" link size="small" @click="openDialog(row)"
              >编辑
            </el-button>
          </template>
        </pure-table>
      </template>
    </PureTableBar>

    <el-dialog
      v-model="dialogVisible"
      :zIndex="200"
      title="车辆绑定"
      width="500px"
      size="small"
      :append-to-body="false"
      custom-class="custom-dialog"
    >
      <el-form
        ref="ref_form_dialog"
        :model="vehicleBean"
        label-width="auto"
        :rules="formRules"
      >
        <el-form-item label="车牌号" prop="numberPlate">
          <el-input
            v-model="vehicleBean.numberPlate"
            autocomplete="off"
            size="small"
            clearable
            placeholder="请输入"
          />
        </el-form-item>
        <el-form-item label="司机">
          <el-select
            v-model="vehicleBean.driverId"
            placeholder="请选择"
            size="small"
            clearable
          >
            <el-option
              v-for="item in list_driver"
              :key="item.id"
              :label="item.nickname"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="路线指定">
          <el-select
            v-model="vehicleBean.pathId"
            placeholder="请选择"
            size="small"
            clearable
            @change="handlePathChange"
          >
            <el-option
              v-for="item in list_path"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="客户" prop="list_customerIds">
          <el-select
            v-model="vehicleBean.list_customerIds"
            placeholder="请选择"
            :collapse-tags="true"
            :collapse-tags-tooltip="true"
            :max-collapse-tags="1"
            multiple
            size="small"
            clearable
          >
            <el-option
              v-for="item in list_customer"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="ps">
          <el-input v-model="vehicleBean.ps" autocomplete="off" size="small" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDialog">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
//:deep(.el-form-item) {
//  margin-bottom: 20px;
//}

:deep(.el-form-item__label) {
  font-weight: normal;
}
</style>
<style>
.el-select-dropdown__item {
  font-size: 13px;
}
</style>
