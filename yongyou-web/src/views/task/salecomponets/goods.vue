<script setup lang="ts">
import { PureTableBar } from "@/components/RePureTableBar";
import { useGoodsHook } from "./hooks/goodshook";
import { useDetail } from "@/utils/routerskip";
import { onUnmounted, ref } from "vue";
import { emitter } from "@/utils/mitt";
import dayjs from "dayjs";
import ExcelJS from "exceljs";
import { saveAs } from "file-saver";
import { json } from "stream/consumers";
const { columns, onSearch, loading, list_data, pagination, form } =
  useGoodsHook();
const { toDetail } = useDetail();

const ref_table = ref();
const ref_from = ref();
const resetForm = formRef => {
  if (!formRef) return;
  formRef.resetFields();
  pagination.currentPage = 1;
  onSearch();
};
emitter.on("notifyChange", change => {
  console.log("收到信息了:" + change);
  onSearch();
});
onUnmounted(() => {
  emitter.off("notifyChange");
});
const gotoDetail = row => {
  toDetail(
    // {productCode:row.productCode,dateRange:form.date},
    { list_item_ids: row.list_item_ids, dateRange: form.date },
    "query",
    "GoodsDetail",
    "/task/goodsdetail",
    "单据"
  );
};
const gotoPrint = row => {
  toDetail(
    { orderIds: -1, itemIds: row.list_item_ids },
    "params",
    "OrderSalePrinter",
    "/printer/ordersale/:orderIds/:itemIds",
    "打印"
  );
};
const exportFile = () => {
  const work = new ExcelJS.Workbook();
  const sheet = work.addWorksheet("销售订单");
  sheet.columns = [
    { header: "序号", width: 10 },
    { header: "货品名称", key: "productName", width: 32 },
    { header: "规格", key: "productSpecNo", width: 10 },
    {
      header: "订货单位",
      key: "transUomName",
      width: 10
      // style: {
      //   alignment: { horizontal: "center", vertical: "middle" }
      // }
    },

    {
      header: "订货量",
      key: "transQty",
      width: 10,
      style: {
        alignment: { horizontal: "left", vertical: "middle" }
      }
    },
    // { header: "分拣量", key: "actualInfo", width: 22 },
    { header: "过称数量", key: "actualQuantity", width: 22 },
    { header: "过称重量", key: "actualWeight", width: 22 },

    {
      header: "分拣进度",
      key: "progress",
      width: 10
      // style: {
      //   alignment: { horizontal: "center", vertical: "middle" }
      // }
    }
  ];

  let title = "日期:" + form.date[0] + "至" + form.date[1];
  let titleRow = sheet.getRow(1);
  sheet.spliceRows(1, 0, [title]);
  titleRow.height = 30;
  titleRow.font = { size: 20, bold: true };

  let titleRow2 = sheet.getRow(2);
  titleRow2.font = { bold: true };
  sheet.getCell("A1").alignment = { horizontal: "center", vertical: "middle" };
  sheet.mergeCells(1, 1, 1, 8);
  sheet.addRows(list_data.value);

  sheet.eachRow((row, rowNumber) => {
    // console.log(row);
    //序号
    if (rowNumber >= 3) {
      row.getCell(1).value = rowNumber - 2;
      row.getCell(1).alignment = { horizontal: "center", vertical: "middle" };

      //如果过称数量是0.0,那么设置为空
      if (row.getCell(6).value == 0.0) {
        //过称数量
        row.getCell(6).value = "";
      }

      if (row.getCell(7).value == 0.0) {
        //过称重量
        row.getCell(7).value = "";
      }

      //让订货量靠左
      // row.getCell(5).alignment = { horizontal: "left", vertical: "middle" };
    }
  });
  addBorderToSheet(sheet);
  let currTime = dayjs().format("YYYY-MM-DD HH:mm:ss");
  const file_name = "销货货品明细" + currTime + ".xlsx";
  work.xlsx.writeBuffer().then(buffer => {
    let blob = new Blob([buffer], { type: "text/plain;charset=utf-8" });
    saveAs(blob, file_name);
  });
};
// 给工作表所有已使用的单元格添加细黑边框（按 rowCount/columnCount 显式遍历，确保合并单元格、addRows 生成的单元格都能命中）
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
      table-key="goods"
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
                style="width: 220px"
                value-format="YYYY-MM-DD"
                format="YYYY-MM-DD"
                type="daterange"
                range-separator="至"
                size="small"
              />
            </el-form-item>
            <el-form-item prop="productName">
              <span style="font-size: 13px">货品名称:&ensp;&ensp;</span>
              <el-input
                v-model="form.productName"
                style="width: 140px"
                placeholder="请输入货品名称"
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
            <el-form-item prop="warehouseName">
              <span style="font-size: 13px">仓库:&ensp;&ensp;</span>
              <el-input
                v-model="form.warehouseName"
                style="width: 140px"
                clearable
                placeholder="请输入仓库"
                size="small"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" size="small" plain @click="onSearch"
                >搜索</el-button
              >
              <el-button plain size="small" @click="resetForm(ref_from)">
                重置</el-button
              >
              <el-button type="primary" size="small" plain @click="exportFile"
                >导出</el-button
              >
            </el-form-item>
          </el-form>
        </div>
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
        >
          <template #operation="{ row }">
            <el-button type="primary" link size="small" @click="gotoDetail(row)"
              >查看</el-button
            >
            <el-button type="primary" link size="small" @click="gotoPrint(row)"
              >打印</el-button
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
