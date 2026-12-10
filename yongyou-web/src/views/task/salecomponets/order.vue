<script setup lang="ts">
import { PureTableBar } from "@/components/RePureTableBar";
import { useOrderHook } from "./hooks/orderhook";
import { emitter } from "@/utils/mitt";
import { debounce } from "@pureadmin/utils";
import { onUnmounted, ref } from "vue";
import { useDetail } from "@/utils/routerskip";
import { message } from "@/utils/message";
import { http } from "@/utils/http";
import { ElMessageBox } from "element-plus";
import ExcelJS from "exceljs";
import { saveAs } from "file-saver";
import dayjs from "dayjs";

const { toDetail, router } = useDetail();

const {
  columns,
  onSearch,
  loading,
  list_data,
  pagination,
  form,
  canManualCreate
} = useOrderHook();
const ref_table = ref();

const ref_from = ref();

function onSizeChange(val) {
  pagination.pageSize = val;
  onSearch();
}

emitter.on("notifyChange", change => {
  console.log("收到信息了:" + change);
  onSearch();
});
const onCurrentChange = val => {
  pagination.currentPage = val;
  onSearch();
};
onUnmounted(() => {
  emitter.off("notifyChange");
});
const resetForm = formRef => {
  if (!formRef) return;
  formRef.resetFields();
  pagination.currentPage = 1;
  onSearch();
};

const gotoCreateOrder = () => {
  router.push("/task/sale/create");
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
const gotoPrint = row => {
  toDetail(
    { orderIds: row.id, itemIds: -1 },
    "params",
    "OrderSalePrinter",
    "/printer/ordersale/:orderIds/:itemIds",
    "打印"
  );
};
const list_select_orders = ref([]);
const handleSelectionChange = val => {
  list_select_orders.value = val;
};

const syncBatch = () => {
  //1.先判断是否有多选到的数据
  if (list_select_orders.value.length == 0) {
    return message("请选择要同步的数据", { type: "warning" });
  }

  const { toggleRowSelection } = ref_table.value.getTableRef();
  const list_result = [];
  for (let order of list_select_orders.value) {
    if (order.finishCount < order.count) {
      toggleRowSelection(order, false);
    } else {
      list_result.push(order);
    }
  }

  if (list_result.length == 0) {
    return message("没有符合条件的单据,请重新选择", { type: "warning" });
  }

  const list_order_ids = list_result.map(item => item.id);

  //2.弹窗进行确认
  ElMessageBox.confirm(
    "一共" + list_order_ids.length + "条单据,确定要批量同步畅捷通吗？",
    "提示",
    {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning"
    }
  ).then(() => {
    //2.如果有数据--那么传递到后端
    http
      .post<any, any>("/ordersale/syncBatch", { data: list_order_ids })
      .then(res => {
        if (res.code == 200) {
          // message("同步成功", { type: "success" });
          message("成功:" + res.data, { type: "success" });
          onSearch(); //直接刷新列表
        } else {
          message(res.msg, { type: "error" });
        }
      });
  });
};
//即时同步----拆分同步
const instantSync = () => {
  //1.先判断是否有多选到的数据
  if (list_select_orders.value.length == 0) {
    return message("请选择要同步的数据", { type: "warning" });
  }

  const { toggleRowSelection } = ref_table.value.getTableRef();
  const list_result = [];
  for (let order of list_select_orders.value) {
    if (order.finishCount == 0) {
      toggleRowSelection(order, false);
    } else {
      list_result.push(order);
    }
  }

  if (list_result.length == 0) {
    return message("没有符合条件的单据,请重新选择", { type: "warning" });
  }

  const list_order_ids = list_result.map(item => item.id);

  //2.弹窗进行确认
  ElMessageBox.confirm(
    "一共" + list_order_ids.length + "条单据,确定要拆单上传畅捷通吗？",
    "提示",
    {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning"
    }
  ).then(() => {
    //2.如果有数据--那么传递到后端
    http
      .post<any, any>("/ordersale/instantSync", { data: list_order_ids })
      .then(res => {
        if (res.code == 200) {
          // message("同步成功", { type: "success" });
          message("成功:" + res.data, { type: "success" });
          onSearch(); //直接刷新列表
        } else {
          message(res.msg, { type: "error" });
        }
      });
  });
};
function getAllIds(list) {
  const ids = [];
  const traverse = items => {
    items.forEach(item => {
      ids.push(item.id);
      if (item.children && item.children.length) {
        traverse(item.children);
      }
    });
  };
  traverse(list);
  return ids;
}

const exportFile = () => {
  if (list_data.value.length == 0) {
    return message("当前没有可导出的单据!", { type: "warning" });
  }
  message("单据请求中....", { type: "warning" });
  loading.value = true;
  // const list_order_ids = list_data.value.map(item => item.id);
  const list_order_ids = getAllIds(list_data.value);
  //使用post请求具体的单据---然后再进行导出
  http
    .post<any, any>("/ordersale/getOrderAndItemsByOrderIds", {
      data: list_order_ids
    })
    .then(res => {
      if (res.code == 200) {
        message("开始导出....", { type: "warning" });
        console.log("qignq就 回来了");
        exportFile2(res.data);
      } else {
        message(res.msg, { type: "error" });
      }
    })
    .finally(() => {
      loading.value = false;
    });
};
const exportFile2 = list_orders => {
  const work = new ExcelJS.Workbook();
  const sheet = work.addWorksheet("销售订单");
  var rowIndex = 1;
  sheet.columns = [
    { header: "日期", width: 16 },
    { header: "单据编码", width: 20 },
    { header: "客户名称", width: 32 },
    { header: "商品名称", width: 32 },
    { header: "规格", width: 10 },
    { header: "预定单位", width: 10 },
    { header: "预定数量", width: 10 },
    { header: "过称数量", width: 10 },
    { header: "过称重量", width: 10 },
    { header: "备注", width: 32 },
    { header: "批号", width: 40 }
  ];
  rowIndex++;

  let title = "日期:" + form.date[0] + "至" + form.date[1];
  let titleRow_2 = sheet.getRow(1);
  sheet.spliceRows(1, 0, [title]);
  titleRow_2.height = 30;
  titleRow_2.font = { size: 20, bold: true };
  let titleRow2_2 = sheet.getRow(2);
  titleRow2_2.font = { bold: true };

  sheet.getCell("A1").alignment = {
    horizontal: "center",
    vertical: "middle"
  };
  sheet.mergeCells(1, 1, 1, 11);
  rowIndex++;

  list_orders.forEach(order => {
    //1.日期---合并列
    const itemCount = order.list_items.length;
    const startRow = rowIndex;
    const endRow = rowIndex + itemCount - 1;

    //日期--合并
    sheet.mergeCells(startRow, 1, endRow, 1);
    sheet.getCell(rowIndex, 1).alignment = {
      horizontal: "center",
      vertical: "middle"
    };
    sheet.getCell(rowIndex, 1).value = order.bizDate;
    //编码--合并
    sheet.mergeCells(startRow, 2, endRow, 2);
    sheet.getCell(rowIndex, 2).alignment = {
      horizontal: "center",
      vertical: "middle"
    };
    sheet.getCell(rowIndex, 2).value = order.code;
    //客户名称
    sheet.mergeCells(startRow, 3, endRow, 3);
    sheet.getCell(rowIndex, 3).alignment = {
      horizontal: "center",
      vertical: "middle"
    };
    sheet.getCell(rowIndex, 3).value = order.soldToCustName;
    //货品信息
    order.list_items.forEach(item => {
      //商品名称
      sheet.getCell(rowIndex, 4).value = item.productName;
      //规格
      sheet.getCell(rowIndex, 5).value = item.productSpecNo;
      //预定单位
      sheet.getCell(rowIndex, 6).value = item.transUomName;
      //预定数量
      sheet.getCell(rowIndex, 7).value = item.transQty;
      //过称数量
      sheet.getCell(rowIndex, 8).value = item.actualQuantity;
      //过称重量
      sheet.getCell(rowIndex, 9).value = item.actualWeight;
      //备注
      sheet.getCell(rowIndex, 10).value = item.comments;
      //批号
      sheet.getCell(rowIndex, 11).value = item.lotNo;
      rowIndex++;
    });

    // rowIndex = endRow + 1; //下一行
  });

  addBorderToSheet(sheet);

  let currTime = dayjs().format("YYYY-MM-DD HH:mm:ss");
  const file_name = "销售明细" + currTime + ".xlsx";
  work.xlsx.writeBuffer().then(buffer => {
    let blob = new Blob([buffer], { type: "text/plain;charset=utf-8" });
    saveAs(blob, file_name);
  });
};
const addBorderToSheet = (sheet: ExcelJS.Worksheet) => {
  const border = {
    top: { style: "thin", color: { argb: "FF000000" } },
    left: { style: "thin", color: { argb: "FF000000" } },
    bottom: { style: "thin", color: { argb: "FF000000" } },
    right: { style: "thin", color: { argb: "FF000000" } }
  } as const;
  const rowCount = sheet.rowCount;
  const colCount = sheet.columnCount;
  for (let r = 1; r <= rowCount; r++) {
    for (let c = 1; c <= colCount; c++) {
      sheet.getCell(r, c).border = border;
    }
  }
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
                style="width: 200px"
                value-format="YYYY-MM-DD"
                format="YYYY-MM-DD"
                type="daterange"
                range-separator="至"
                size="small"
              />
            </el-form-item>
            <el-form-item prop="soldToCustName">
              <span style="font-size: 13px">客户名称:&ensp;&ensp;</span>
              <el-input
                v-model="form.soldToCustName"
                style="width: 140px"
                placeholder="请输入客户名称"
                clearable
                size="small"
              />
            </el-form-item>
            <el-form-item prop="orderCode">
              <span style="font-size: 13px">订单编码:&ensp;&ensp;</span>
              <el-input
                v-model="form.orderCode"
                style="width: 140px"
                placeholder="请输入订单编码"
                clearable
                size="small"
              />
            </el-form-item>
            <el-form-item prop="pathName">
              <span style="font-size: 13px">路线:&ensp;&ensp;</span>
              <el-input
                v-model="form.pathName"
                style="width: 140px"
                clearable
                placeholder="请输入路线"
                size="small"
              />
            </el-form-item>
            <!--            <el-form-item prop="warehouseName">-->
            <!--              <span style="font-size: 13px">仓库:&ensp;&ensp;</span>-->
            <!--              <el-input-->
            <!--                v-model="form.warehouseName"-->
            <!--                style="width: 140px"-->
            <!--                clearable-->
            <!--                placeholder="请输入仓库"-->
            <!--                size="small"-->
            <!--              />-->
            <!--            </el-form-item>-->
            <el-form-item prop="synced">
              <span style="font-size: 13px">同步状态:&ensp;&ensp;</span>
              <el-select
                v-model="form.synced"
                style="width: 100px"
                size="small"
              >
                <el-option label="全部" :value="-1" />
                <el-option label="已同步" :value="1" />
                <el-option label="未同步" :value="0" />
              </el-select>
            </el-form-item>
            <el-form-item prop="documentOrigin">
              <span style="font-size: 13px">单据来源:&ensp;&ensp;</span>
              <el-select
                v-model="form.documentOrigin"
                style="width: 115px"
                size="small"
              >
                <el-option label="全部" value="" />
                <el-option label="好业财同步" value="HYC_PULL" />
                <el-option label="Web手工" value="MANUAL_WEB" />
                <el-option label="移动端" value="MANUAL_ANDROID" />
              </el-select>
            </el-form-item>

            <div class="flex mt-2">
              <el-form-item>
                <el-button
                  plain
                  type="primary"
                  size="small"
                  @click="onSearch(false)"
                  >搜索</el-button
                >
                <el-button plain size="small" @click="resetForm(ref_from)"
                  >重置</el-button
                >
              </el-form-item>
              <el-button
                v-if="canManualCreate"
                type="success"
                size="small"
                @click="gotoCreateOrder"
                >新增销售订单
              </el-button>
              <el-button type="primary" size="small" @click="onSearch(true)"
                >远程同步
              </el-button>
              <el-button type="primary" size="small" @click="syncBatch"
                >批量上传
              </el-button>
              <el-button type="primary" size="small" @click="instantSync"
                >拆分上传
              </el-button>

              <el-button type="primary" size="small" @click="exportFile"
                >导出
              </el-button>
            </div>
          </el-form>
        </div>
      </template>
      <template v-slot="{ size, dynamicColumns }">
        <pure-table
          ref="ref_table"
          :border="true"
          adaptive
          class="mt-2"
          align-whole="center"
          row-key="id"
          size="small"
          default-expand-all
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
          @selection-change="handleSelectionChange"
          @page-size-change="onSizeChange"
          @page-current-change="onCurrentChange"
        >
          <template #operation="{ row }">
            <el-button type="primary" link size="small" @click="gotoDetail(row)"
              >查看
            </el-button>
            <el-button type="primary" link size="small" @click="gotoPrint(row)"
              >打印
            </el-button>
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
