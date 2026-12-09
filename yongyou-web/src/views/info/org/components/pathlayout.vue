<script setup lang="ts">
import { PureTableBar } from "@/components/RePureTableBar";
import { onMounted, ref, reactive, computed } from "vue";
import PathCustLayoutMap from "./pathcustlayoutmap.vue";

import usePathLayoutHooks from "./pathlayouthook";
import { http } from "@/utils/http";
import { message } from "@/utils/message";

const {
  loading,
  list_data,
  pagination,
  columns,
  form,
  list_path,
  onSearch,
  list_drivers,
  list_vehicles
} = usePathLayoutHooks();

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
const unbindPath = row => {
  loading.value = true;
  http
    .get<any, any>("/org/unBindPath", {
      params: {
        orgId: row.id
      }
    })
    .then(res => {
      if (res.code == 200) {
        onSearch();
      }
    });
};
const showMap = ref(false);
const pathName = ref(""); //线路名称
const total_order_count = ref(0);
const total_cust_ids = ref("");
const openMap = () => {
  //1.将没有路线的过滤出来???
  if (list_data.value.length == 0) return message("没有订单,无法排线");
  total_cust_ids.value = list_data.value.map(org => org.id).join(",");
  total_order_count.value = list_data.value
    .map(org => org.countOrders)
    .reduce((a, b) => a + b, 0);
  pathName.value = list_path.value.find(path => path.id == form.pathId).name;
  showMap.value = true;
};

const surecallback = () => {
  showMap.value = false;
  onSearch();
};
</script>

<template>
  <div>
    <PureTableBar :columns="columns" title="" @refresh="onSearch">
      <template #buttons>
        <div>
          <el-form
            ref="ref_from"
            :model="form"
            size="small"
            inline
            style="margin-right: 8px"
          >
            <el-form-item label="线路选择:">
              <el-select
                v-model="form.pathId"
                style="width: 120px"
                placeholder="请选择"
                size="small"
              >
                <el-option
                  v-for="item in list_path"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="车辆选择:">
              <el-select
                v-model="form.vehicleId"
                style="width: 120px"
                placeholder="请选择"
                size="small"
              >
                <el-option
                  v-for="item in list_vehicles"
                  :key="item.id"
                  :label="item.numberPlate"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="司机选择:">
              <el-select
                v-model="form.driverId"
                style="width: 120px"
                placeholder="请选择"
                size="small"
              >
                <el-option
                  v-for="item in list_drivers"
                  :key="item.id"
                  :label="item.nickname"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item prop="date" label="发货日期:">
              <el-date-picker
                v-model="form.date"
                style="width: 120px"
                value-format="YYYY-MM-DD"
                format="YYYY-MM-DD"
                type="date"
                size="small"
                :clearable="false"
              />
            </el-form-item>
            <el-form-item label="下单情况:" prop="placeOrderState">
              <el-select
                v-model="form.placeOrderState"
                style="width: 100px"
                placeholder="请选择"
                size="small"
              >
                <el-option label="全部" :value="-1" />
                <el-option label="有订单" :value="1" />
                <el-option label="无订单" :value="0" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" size="small" plain @click="onSearch"
                >搜索</el-button
              >
              <el-button plain size="small" @click="resetForm(ref_from)">
                重置</el-button
              >
              <el-button type="primary" size="small" plain @click="openMap"
                >使用地图排序</el-button
              >
            </el-form-item>
          </el-form>
        </div>
      </template>

      <template v-slot="{ size, dynamicColumns }">
        <!--        :row-style="{height:'60px'}"-->
        <div>
          <!--         <el-button @click="onSearch" type="primary" size="small" plain>使用地图排序</el-button>-->
        </div>
        <pure-table
          :ref="ref_table"
          adaptive
          class="pretable"
          align-whole="center"
          row-key="id"
          border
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
            <el-popconfirm title="确定要解绑吗？" @confirm="unbindPath(row)">
              <template #reference>
                <el-button v-if="row.pathId" link size="small" type="primary"
                  >解绑</el-button
                >
              </template>
            </el-popconfirm>
          </template>
        </pure-table>
      </template>
    </PureTableBar>

    <PathCustLayoutMap
      v-if="showMap"
      :total_cust_ids="total_cust_ids"
      :pathname="pathName"
      :total_order_count="total_order_count"
      @close="showMap = false"
      @surecallback="surecallback"
    />
  </div>
</template>

<style scoped lang="scss">
:deep(.el-form-item) {
  margin-bottom: 0;
}

//:deep(.custom-css){
//  padding-bottom: 0px !important;
//}
.pure-table :deep(.el-select__wrapper) {
  box-shadow: none;
  background-color: transparent;
}

.pure-table :deep(.el-select__wrapper.is-hovering:not(.is-focused)) {
  box-shadow: none;
}
//:deep(.el-select__wrapper) {
//  box-shadow: none;
//  background-color: transparent;
//}
//:deep(.el-select__wrapper.is-hovering:not(.is-focused)) {
//  box-shadow: none;
//}
</style>
