<script setup lang="ts">
import { PureTableBar } from "@/components/RePureTableBar";
import { onMounted, ref, reactive, h } from "vue";
import { http } from "@/utils/http";
import { message } from "@/utils/message";
import { PaginationProps } from "@pureadmin/table";
import MapOrg from "./orgMap.vue";
import { addDialog } from "@/components/ReDialog/index";
import OrgMap from "@/views/info/org/components/orgMap.vue";
import { ElMessageBox } from "element-plus";

// defineOptions({
//   name: 'Org'
// })
const loading = ref(false);
const ref_table = ref();
const list_data = ref([]);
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
    prop: "name",
    label: "名称",
    width: 240,
    align: "left"
  },
  {
    prop: "code",
    label: "编码",
    width: 180,
    align: "left"
  },
  {
    prop: "partnerTypeName",
    label: "属性",
    width: 180,
    align: "left"
  },
  {
    prop: "address",
    label: "地址",
    width: 180,
    align: "left"
  },
  {
    prop: "description",
    label: "备注",
    width: 180,
    align: "left"
  },
  {
    prop: "pathName",
    label: "路线",
    width: 180,
    align: "left"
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
});
const list_path = ref([]);
const onSearchPath = async () => {
  const { data } = await http.get<any, any>("/path/list");
  list_path.value = data;
};
const onSearch = async () => {
  loading.value = true;
  const { data } = await http.get<any, any>("/org/list", {
    params: {
      currentPage: pagination.currentPage,
      pageSize: pagination.pageSize,
      orgname: form.orgname,
      orgpath: form.orgpath
    }
  });
  pagination.total = data.total;
  pagination.pageSize = data.size;
  list_data.value = data.records;
  loading.value = false;
};
const syncRemoteOrg = () => {
  loading.value = true;
  http
    .get<any, any>("/org/syncRemoteOrg")
    .then(res => {
      if (res.code == 200) {
        message("同步成功", { type: "success" });
      } else {
        message(res.msg, { type: "error" });
      }
    })
    .finally(() => {
      loading.value = false;
    });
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
const orgBean = ref<any>({});
const dialogVisible = ref(false);
const openDialog = row => {
  orgBean.value = row;
  dialogVisible.value = true;
};

const confirmDialog = () => {
  ElMessageBox.confirm("此更新会关联单据信息更新,确认更行吗？", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning"
  })
    .then(() => {
      loading.value = true;
      http.post<any, any>("/org/update", { data: orgBean.value }).then(res => {
        if (res.code == 200) {
          dialogVisible.value = false;
          message("绑定路线成功", { type: "success" });
          onSearch();
        } else {
          message(res.msg, { type: "error" });
        }
      });
    })
    .finally(() => {
      loading.value = false;
    });
};

const handlePathChange = selectedPathId => {
  if (selectedPathId) {
    const selectPath = list_path.value.find(item => item.id === selectedPathId);
    orgBean.value.pathName = selectPath ? selectPath.name : "";
  } else {
    orgBean.value.pathName = "";
  }
};
const ref_org = ref();
// const showMapdialog = (org)=>{
//   addDialog({
//     title: org.name,
//     props: {
//       lnglat: org.lnglat,
//       // lnglat: "abc",
//     },
//     width: "60%",
//     draggable: true,
//     fullscreenIcon: true,
//     closeOnClickModal: true,
//     // hideFooter: true,
//     contentRenderer: () => h(OrgMap, {ref: ref_org}),
//     beforeSure: (done, {options}) => {
//       console.log(ref_org.value.select_poi)
//       org.lnglat = ref_org.value.select_poi
//       done()
//     }
//   } )
// }
const showMap = ref(false);
const selectSure = poi => {
  console.log(poi);
  orgBean.value.address = poi.address;
  orgBean.value.lnglat = poi.lnglat.join(",");
  showMap.value = false;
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
              >搜索</el-button
            >
            <el-button plain size="small" @click="resetForm(ref_from)">
              重置</el-button
            >
            <el-button plain size="small" @click="syncRemoteOrg">
              远程同步</el-button
            >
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
              >编辑</el-button
            >
          </template>
        </pure-table>
      </template>
    </PureTableBar>

    <el-dialog
      v-model="dialogVisible"
      :zIndex="200"
      title="路线绑定"
      width="500px"
      :append-to-body="false"
      custom-class="custom-dialog"
    >
      <el-form :model="orgBean" label-width="auto">
        <el-form-item label="单位名称" prop="name">
          <el-input
            v-model="orgBean.name"
            autocomplete="off"
            clearable
            placeholder="请输入"
            :disabled="true"
          />
        </el-form-item>

        <div class="flex" style="margin-top: 20px">
          <el-form-item label="账号" prop="account">
            <el-input
              v-model="orgBean.account"
              autocomplete="off"
              clearable
              placeholder="请输入"
            />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="orgBean.password"
              autocomplete="off"
              show-password
              type="password"
              placeholder="请输入"
            />
          </el-form-item>
        </div>

        <el-form-item label="路线指定" style="margin-top: 20px">
          <el-select
            v-model="orgBean.pathId"
            placeholder="请选择"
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
        <el-form-item label="定位" prop="lnglat" style="margin-top: 20px">
          <el-input
            v-model="orgBean.address"
            readonly
            placeholder="请选择"
            @click="showMap = true"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDialog">确定</el-button>
      </template>
    </el-dialog>
    <MapOrg
      v-if="showMap"
      :title="orgBean.name"
      @close="showMap = false"
      @sure="selectSure"
    />
  </div>
</template>

<style scoped lang="scss">
:deep(.el-form-item) {
  margin-bottom: 0;
}
/* 自定义对话框样式 */
:deep(.el-dialog) {
  margin-top: 320px !important;
}
</style>
