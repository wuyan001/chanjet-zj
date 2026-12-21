<script setup lang="ts">
import { PureTableBar } from "@/components/RePureTableBar";
import { useOrderHook } from "./hooks/orderhook";
import { emitter } from "@/utils/mitt";
import { debounce } from "@pureadmin/utils";
import { onUnmounted, ref } from "vue";
import { useDetail } from "@/utils/routerskip";
import { message } from "@/utils/message";
import { http } from "@/utils/http";
import { ElLoading, ElMessageBox } from "element-plus";
import ExcelJS from "exceljs";
import { saveAs } from "file-saver";
import dayjs from "dayjs";

const { toDetail } = useDetail();

const { columns, onSearch, loading, list_data, pagination, form } =
  useOrderHook();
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
const gotoNew = row => {
  toDetail(
    { orderId: row.id || -1 },
    "params",
    "SaleOrder",
    "/task/newsale/:orderId",
    "单据"
  );
};
//编辑: 只能编辑手工创建、未回传畅捷通且未与畅捷通同步创建销售订单的单据
const gotoEdit = row => {
  if (row.sourceType !== 0) {
    return message("只有手工创建的单据才能编辑", { type: "warning" });
  }
  if (row.synced) {
    return message("单据已同步到畅捷通，不能编辑", { type: "warning" });
  }
  if (row.cjtCreated) {
    return message("单据已在畅捷通创建销售订单，不能编辑", {
      type: "warning"
    });
  }
  gotoNew(row);
};
//删除: 只能删除手工创建且未与畅捷通同步创建销售订单的单据
const gotoDelete = row => {
  if (row.sourceType !== 0) {
    return message("只有手工创建的单据才能删除", { type: "warning" });
  }
  if (row.cjtCreated) {
    return message("单据已在畅捷通创建销售订单，不能删除", {
      type: "warning"
    });
  }
  ElMessageBox.confirm(
    `确定要删除单据 ${row.code}（客户:${row.soldToCustName}）吗？删除后不可恢复。`,
    "删除确认",
    {
      confirmButtonText: "确定删除",
      cancelButtonText: "取消",
      type: "warning"
    }
  )
    .then(() => {
      http
        .get<any, any>("/ordersale/delete", {
          params: { orderSaleId: row.id }
        })
        .then(res => {
          message(res.data || "删除成功", { type: "success" });
          onSearch();
        });
    })
    .catch(() => {});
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
//批量创建销售订单: 仅允许【手工创建】且【未在畅捷通创建销售订单】的单据, 逐条轮询创建
const batchCreateCjt = () => {
  //1.先判断是否有多选到的数据
  if (list_select_orders.value.length == 0) {
    return message("请选择要创建销售订单的数据", { type: "warning" });
  }

  //2.校验: 混有不符条件的单据时整批拦截
  const list_invalid = list_select_orders.value.filter(
    item => item.sourceType !== 0 || item.cjtCreated
  );
  if (list_invalid.length > 0) {
    const tips = list_invalid
      .map(item => {
        const reason =
          item.sourceType !== 0 ? "非手工创建" : "已在畅捷通创建销售订单";
        return `单号:${item.code} 客户:${item.soldToCustName}（${reason}）`;
      })
      .join("<br/>");
    ElMessageBox.alert(
      `以下单据不符合批量创建条件, 仅允许【手工创建】且【未在畅捷通创建销售订单】的单据:<br/>${tips}`,
      "无法批量创建",
      {
        confirmButtonText: "知道了",
        dangerouslyUseHTMLString: true,
        type: "warning"
      }
    ).catch(() => {});
    return;
  }

  const list_orders = [...list_select_orders.value];

  //3.弹窗进行确认
  ElMessageBox.confirm(
    `一共${list_orders.length}条单据,确定要在畅捷通好业财逐条创建销售订单吗？`,
    "批量创建确认",
    {
      confirmButtonText: "确定创建",
      cancelButtonText: "取消",
      type: "warning"
    }
  )
    .then(async () => {
      //4.逐条轮询创建--单条失败不中断, 最后统一汇总
      const loading_instance = ElLoading.service({
        lock: true,
        text: `正在创建销售订单 0/${list_orders.length} ...`
      });
      const list_success = [];
      const list_fail = [];
      try {
        for (let i = 0; i < list_orders.length; i++) {
          const order = list_orders[i];
          loading_instance.setText(
            `正在创建销售订单 ${i + 1}/${list_orders.length}: ${order.code}`
          );
          try {
            const res = await http.get<any, any>("/ordersale/createCjt", {
              params: { orderSaleId: order.id }
            });
            order.cjtCreated = true;
            list_success.push({ code: order.code, cjtId: res.data });
          } catch {
            //请求拦截器已提示错误信息, 这里只记录失败单据
            list_fail.push(order);
          }
        }
      } finally {
        loading_instance.close();
      }

      //5.汇总结果
      const tips = [
        `成功创建:${list_success.length}条, 失败:${list_fail.length}条`
      ];
      if (list_success.length > 0) {
        tips.push(
          `成功单号:<br/>${list_success
            .map(item => `${item.code} → 畅捷通id:${item.cjtId}`)
            .join("<br/>")}`
        );
      }
      if (list_fail.length > 0) {
        tips.push(
          `失败单号:<br/>${list_fail
            .map(item => `${item.code} 客户:${item.soldToCustName}`)
            .join("<br/>")}`
        );
      }
      ElMessageBox.alert(tips.join("<br/><br/>"), "批量创建完成", {
        confirmButtonText: "知道了",
        dangerouslyUseHTMLString: true,
        type: list_fail.length > 0 ? "warning" : "success"
      }).catch(() => {});

      onSearch(); //直接刷新列表
    })
    .catch(() => {});
};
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

  //2.校验: 手工创建但还没在畅捷通创建销售订单的单据, 不允许同步
  const list_uncreated = list_result.filter(
    item => item.sourceType === 0 && !item.cjtCreated
  );
  if (list_uncreated.length > 0) {
    const tips = list_uncreated
      .map(item => `单号:${item.code} 客户:${item.soldToCustName}`)
      .join("<br/>");
    ElMessageBox.alert(
      `以下手工创建的单据还没有在畅捷通创建销售订单:<br/>${tips}<br/>请先在列表【畅捷通】列创建销售订单后再同步`,
      "无法同步",
      {
        confirmButtonText: "知道了",
        dangerouslyUseHTMLString: true,
        type: "warning"
      }
    ).catch(() => {});
    return;
  }

  const list_order_ids = list_result.map(item => item.id);

  //3.弹窗进行确认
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
    // { header: "单据编码", width: 20 },
    { header: "客户名称", width: 32 },
    { header: "商品名称", width: 32 },
    // { header: "规格", width: 10 },
    { header: "预定单位", width: 10 },
    { header: "预定数量", width: 10 },
    // { header: "过称数量", width: 10 },
    { header: "过称重量", width: 10 },
    // { header: "备注", width: 32 },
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
  // sheet.mergeCells(1, 1, 1, 11);
  sheet.mergeCells(1, 1, 1, 7);
  rowIndex++;

  list_orders.forEach(order => {
    //1.日期---合并列
    const itemCount = order.list_items.length;
    const startRow = rowIndex;
    const endRow = rowIndex + itemCount - 1;

    //日期--合并
    // let columnIndex = 1;

    sheet.mergeCells(startRow, 1, endRow, 1);
    sheet.getCell(rowIndex, 1).alignment = {
      horizontal: "center",
      vertical: "middle"
    };
    sheet.getCell(rowIndex, 1).value = order.bizDate;
    //编码--合并
    // sheet.mergeCells(startRow, 2, endRow, 2);
    // sheet.getCell(rowIndex, 2).alignment = {
    //   horizontal: "center",
    //   vertical: "middle"
    // };
    // sheet.getCell(rowIndex, 2).value = order.code;
    //客户名称
    // sheet.mergeCells(startRow, 3, endRow, 3);
    sheet.mergeCells(startRow, 2, endRow, 2);
    // sheet.getCell(rowIndex, 3).alignment = {
    sheet.getCell(rowIndex, 2).alignment = {
      horizontal: "center",
      vertical: "middle"
    };
    // sheet.getCell(rowIndex, 3).value = order.soldToCustName;
    sheet.getCell(rowIndex, 2).value = order.soldToCustName;
    //货品信息
    order.list_items.forEach(item => {
      let columnIndex = 3;
      //商品名称
      // sheet.getCell(rowIndex, 4).value = item.productName;
      sheet.getCell(rowIndex, columnIndex++).value = item.productName;
      //规格
      // sheet.getCell(rowIndex, 5).value = item.productSpecNo;
      //预定单位
      sheet.getCell(rowIndex, columnIndex++).value = item.transUomName;
      //预定数量
      sheet.getCell(rowIndex, columnIndex++).value = item.transQty;
      //过称数量
      // sheet.getCell(rowIndex, 8).value = item.actualQuantity;
      //过称重量
      sheet.getCell(rowIndex, columnIndex++).value = item.actualWeight;
      //备注
      // sheet.getCell(rowIndex, 10).value = item.comments;
      //批号
      sheet.getCell(rowIndex, columnIndex++).value = item.lotNo;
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
    <PureTableBar
      title=""
      :columns="columns"
      table-key="order"
      @refresh="onSearch"
    >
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
            <el-form-item prop="cjtCreated">
              <span style="font-size: 13px">畅捷通创建:&ensp;&ensp;</span>
              <el-select
                v-model="form.cjtCreated"
                style="width: 110px"
                size="small"
                placeholder="请选择"
              >
                <el-option label="全部" :value="-1" />
                <el-option label="已创建" :value="1" />
                <el-option label="未创建" :value="0" />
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
              <el-button type="primary" size="small" @click="gotoNew"
                >创建
              </el-button>
              <el-button type="primary" size="small" @click="batchCreateCjt"
                >批量创建
              </el-button>
            </div>
          </el-form>
        </div>
      </template>
      <template v-slot="{ dynamicColumns }">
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
            <div class="flex">
              <el-button
                type="primary"
                link
                size="small"
                @click="gotoDetail(row)"
                >查看
              </el-button>

              <el-button
                type="primary"
                link
                size="small"
                @click="gotoPrint(row)"
                >打印
              </el-button>
              <el-button
                v-if="row.sourceType === 0 && !row.cjtCreated"
                type="primary"
                link
                size="small"
                @click="gotoEdit(row)"
                >编辑
              </el-button>
              <el-button
                v-if="row.sourceType === 0 && !row.cjtCreated"
                type="danger"
                link
                size="small"
                @click="gotoDelete(row)"
                >删除
              </el-button>
            </div>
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
:deep(.el-button + .el-button) {
  margin-left: 6px;
}
</style>
