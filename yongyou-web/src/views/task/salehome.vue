<script setup lang="ts">
import Order from "./salecomponets/order.vue";
import Goods from "./salecomponets/goods.vue";
import { onUnmounted, ref } from "vue";
import { ElMessageBox } from "element-plus";
import { useUserStore } from "@/store/modules/user";
import { message } from "@/utils/message";
import { emitter } from "@/utils/mitt";

import ExcelJS from "exceljs";
import { http } from "@/utils/http";

const currIndex = ref(0);
defineOptions({
  name: "SaleHome"
});
const userStore = useUserStore();
const items = [
  {
    title: "客户维度",
    component: Order
  },
  {
    title: "货品维度",
    component: Goods
  }
];
// const ref_input_file = ref();
// // const importOrderType = ref("1");
// const uploadLoading = ref(false);
// const importFile = () => {
//   //当前账号是T+还是好业财---其实内部是知道的
//
//   ElMessageBox.confirm(`确定导入${userStore.appName2}的销售订单吗?`, "提示", {
//     confirmButtonText: "确定",
//     cancelButtonText: "取消",
//     type: "warning"
//   }).then(() => {
//     ref_input_file.value.click();
//   });
// };
const activeComponent = ref();

const list_upload_order_items = ref([]);
// const handlerImportFile = async e => {
//   list_upload_order_items.value = [];
//   const file = e.target.files[0];
//   if (file) {
//     message("文件内容加载中，请稍后...", { type: "info" });
//     uploadLoading.value = true;
//     const arrayBuffer = await file.arrayBuffer();
//     const workbook = new ExcelJS.Workbook();
//     try {
//       await workbook.xlsx.load(arrayBuffer);
//       // 获取第一个工作表
//       const worksheet = workbook.getWorksheet(1);
//
//       const rowTitle = worksheet.getRow(2);
//       const orderDate = rowTitle.getCell(1).value; //单据日期
//       const orderCode = rowTitle.getCell(2).value; //单据编码
//       if (orderDate != "*单据日期" || orderCode != "*单据编号") {
//         return message("文件内容格式不正确,请联系开发人员!", { type: "error" });
//       }
//       message("资料解析中，请稍后...", { type: "info" });
//
//       const list_upload_order_items = [];
//       worksheet?.eachRow((row, rowNumber) => {
//         if (rowNumber > 2) {
//           // if (rowNumber == 3) {
//           //   console.log("-------------------------");
//           //   console.log(row.values);
//           // }
//           const item = {
//             bizDate: row.values[1], // 单据日期
//             code: row.values[2], // 单据编号
//             soldToCustCode: row.values[6], // 客户编码
//             expectedDeliveryDate: row.values[15], // 预计交货日期
//             soldToCustName: row.values[41], // 终端客户
//             warehouseCode: row.values[45], // 仓库编码
//             productCode: row.values[51], // 存货编码
//             productName: row.values[52], // 存货名称
//             transUomName: row.values[54], // 销售单位
//             productBaseUomName: row.values[54], // 主单位
//             transQty: row.values[55], // 数量
//             vAvailSalesBaseQty: row.values[56], // 换算率
//             trans2UomName: row.values[57], // 计量单位2
//             trans2Qty: row.values[58], // 数量2
//             productSpecNo: row.values[59], // 商品规格（斤）
//             listPrice: row.values[62], // 报价
//             discount: row.values[63], // 折扣%
//             netPriceWithTax: row.values[65], // 含税单价
//             netAmountWithTax: row.values[66], // 含税金额
//             isFreeGift: row.values[70], // 赠品
//             comments: row.values[71] // 明细备注
//           };
//           if (item.bizDate) {
//             item.bizDate = item.bizDate.toISOString().split("T")[0];
//           }
//           if (item.expectedDeliveryDate) {
//             item.expectedDeliveryDate = item.expectedDeliveryDate
//               .toISOString()
//               .split("T")[0];
//           }
//           list_upload_order_items.push(item);
//         }
//       });
//       if (list_upload_order_items.length == 0) {
//         return message("文件内容无明细,请检查文件内容!", {
//           type: "error"
//         });
//       }
//       //进行上传
//       message("资料上传中，请稍后...", { type: "info" });
//       http
//         .post<any, any>("/ordersale/importFileTPlus", {
//           data: list_upload_order_items
//         })
//         .then(res => {
//           if (res.code == 200) {
//             message("上传成功", { type: "success" });
//             console.log("刷新单据-----");
//             emitter.emit("notifyChange", true);
//           } else {
//             message(res.msg, { type: "error" });
//           }
//         });
//     } catch (e) {
//       message("文件解析失败:" + e.toString(), { type: "error" });
//     } finally {
//       uploadLoading.value = false;
//       e.target.value = "";
//     }
//   } else {
//     message("请选择文件", { type: "warning" });
//   }
// };
</script>

<template>
  <div>
    <div class="bg-white">
      <div class="flex items-center justify-between mr-4">
        <el-tabs v-model="currIndex" type="card">
          <el-tab-pane
            v-for="(item, index) in items"
            :key="index"
            style="font-size: 10px !important"
            :label="item.title"
            :name="index"
          />
        </el-tabs>
      </div>
    </div>
    <component :is="items[currIndex].component" ref="activeComponent" />
  </div>
</template>

<style scoped lang="scss">
.container {
  :deep(.el-tabs__item) {
    font-size: 10px !important;
  }
}
:deep(.el-tabs__header) {
  margin: 0;
}
</style>
