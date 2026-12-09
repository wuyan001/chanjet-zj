<script setup lang="ts">
import { computed, getCurrentInstance, onMounted, ref } from "vue";
import { http } from "@/utils/http";
import Print from "@/utils/print";
import { useDetail } from "@/utils/routerskip";
import { message } from "@/utils/message";

defineOptions({
  name: "OrderSalePrinter"
});
const { getParameter, initToDetail } = useDetail();
const orderIds = getParameter.orderIds;
const itemIds = getParameter.itemIds;
initToDetail("params");
const fontSize = ref(13);

onMounted(() => {
  const fontsize = localStorage.getItem("print-font-size") || 13;
  fontSize.value = Number(fontsize);
  searchLabel();
  onSearchData();
});
const loading = ref(false);
// const labelData = ref<any>({});
const list_data = ref<any[]>([]);

// 标签打印机 DPI（热敏标签机常见 203dpi）。浏览器按 96dpi 渲染 px，
// 需把打印机 dot 换算为 px：px = dot * 96 / DPI。若实际字号偏大/偏小，调整此常量即可。
// const PRINTER_DPI = 203;

const labelConfig = ref<any>({});
const widgets = ref<any[]>([]);

// 控件定位：leftPercent / topPercent 为 0~1 的小数，转成百分比做绝对定位
const widgetStyle = (w: any) => {
  const left = parseFloat(w.leftPercent) || 0;
  const top = parseFloat(w.topPercent) || 0;
  const size = Number(w.textSize ?? labelConfig.value?.defaultTextSize ?? 32);
  // const fontPx = (size * 96) / PRINTER_DPI;
  // const fontPx = 13;
  return {
    left: `${(left * 100).toFixed(4)}%`,
    top: `${(top * 100).toFixed(4)}%`,
    // fontSize: `${fontPx.toFixed(2)}px`
    fontSize: `${fontSize.value.toFixed(2)}px`
  } as Record<string, string>;
};

const searchLabel = async () => {
  loading.value = true;
  const { data } = await http.get<any, any>("/printlabel/getLableByOrgId", {});
  // labelData.value = data;
  labelConfig.value = data[0] ?? {};
  widgets.value = data[0].widgets;
  loading.value = false;
};
const onSearchData = async () => {
  loading.value = true;
  if (orderIds != "-1") {
    const { data } = await http.get<any, any>(
      "/orderSalePrinter/listByOrderIds",
      {
        params: { orderIds: orderIds }
      }
    );
    list_data.value = data;
  } else if (itemIds != "-1") {
    const { data } = await http.get<any, any>(
      "/orderSalePrinter/listByItemIds",
      {
        params: { itemIds: itemIds }
      }
    );
    list_data.value = data;
  }

  loading.value = false;
};
const getContent = (tag, item) => {
  if (tag == "品名") {
    return item.productName;
  } else if (tag == "规格") {
    if (item.productSpecNo) {
      return "规格:" + item.productSpecNo;
    } else {
      return "规格:";
    }
  } else if (tag == "订货量") {
    return "订货量:" + item.transQty + item.transUomName;
  } else if (tag == "分拣量" || tag == "实收量") {
    if (item.isWeigh) {
      return "分拣量:" + item.actualWeight + item.transUomName;
    } else {
      return "分拣量:" + item.actualQuantity + item.transUomName;
    }
  } else if (tag == "客户") {
    return item.soldToCustName;
  } else if (tag == "分拣员") {
    return "分拣员:" + item.workerName;
  } else if (tag == "路线") {
    return "路线:" + item.pathName;
  }
  // else if (tag == "司机") {
  //   return "司机:" + item.orderSale.driverName;
  // }
  // else if (tag == "车辆") {
  //   return "车辆:" + item.orderSale.numberPlate;
  // }
  else if (tag == "筐号") {
    return "筐号:" + String(item.index2).padStart(3, "0");
  } else if (tag == "分拣日期") {
    return item.finishTime;
  } else if (tag == "送货日期") {
    return "送货日期:" + item.orderSale.expectedDeliveryDate;
  }
};
const print = () => {
  // Print(".container2");
  Print(".print_label", {
    printDoneCallBack: function () {
      //只要进入到打印预览--就会触发这里
      console.log("打印完成");
      message("打印已完成或者取消", { type: "warning" });
    }
  });
};
// const refreshUi = () => {
//   getCurrentInstance().proxy.$forceUpdate();
// };

const changeFontSize = val => {
  localStorage.setItem("print-font-size", val);
};
</script>

<template>
  <div>
    <el-card
      shadow="never"
      class="btn-print float-right mr-4"
      style="width: 480px"
    >
      <div class="pl-4 mb-2">
        <div class="flex justify-between">
          <span>共 {{ list_data.length }} 个标签</span>
          <el-button
            class="mt-2 ml-4"
            type="primary"
            size="small"
            @click="print"
            >打印
          </el-button>
        </div>
        <div class="flex items-center">
          <span>字体大小: </span>
          <el-input-number
            v-model="fontSize"
            controls-position="right"
            :min="13"
            size="small"
            :max="100"
            @change="changeFontSize"
          />
          <!--          <el-button-->
          <!--            style="margin-left: 14px"-->
          <!--            type="primary"-->
          <!--            size="small"-->
          <!--            @click="refreshUi"-->
          <!--            >重新渲染</el-button-->
          <!--          >-->
        </div>
      </div>
    </el-card>

    <div class="print_label">
      <div v-for="item in list_data" :key="item.id">
        <div
          class="container2"
          :style="{
            width: labelConfig.labelWidth + 'mm',
            height: labelConfig.labelHeight + 'mm'
          }"
        >
          <span
            v-for="w in widgets"
            :key="w.id"
            class="label-widget"
            :style="widgetStyle(w)"
          >
            <!--        {{ item[w.fieldName] }}-->
            {{ getContent(w.tag, item) }}
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss">
@media print {
  @page {
    margin: 0; //消除浏览器默认页边距对固定尺寸标签的挤压；
    // 如果打印机驱动支持自定义纸张，可启用下面这行并调整尺寸
    // size: 60mm 41mm;
  }

  html,
  body {
    // 消除浏览器默认边距
    margin: 0;
    padding: 0;
    height: auto !important;
  }

  .btn-print {
    display: none;
  }

  //.container2 {
  //  outline: none !important;
  //}
  .container2 {
    page-break-after: always; // 每个标签后强制分页，保证单个标签不会被截断
    page-break-inside: avoid; // 防止标签内部被截断
    background-color: #fff !important;

    &:last-child {
      page-break-after: auto; // 最后一个标签后不再分页，避免末尾空白页
    }
  }
}

.print_label {
  .container2 {
    position: relative;
    overflow: hidden;
    box-sizing: border-box;
    outline: 1px dashed #bbb; // 调试用，便于观察标签边界，打印时自动隐藏
    background-color: lightgray;
    .label-widget {
      position: absolute;
      //white-space: nowrap;
      //line-height: 1;
      display: -webkit-box; /* 必须，否则 line-clamp 不生效 */
      -webkit-box-orient: vertical; /* 必须，垂直排列 */
      -webkit-line-clamp: 2; /* 最多显示 2 行 */
      overflow: hidden; /* 必须，超出隐藏 */
      text-overflow: ellipsis; /* 超出显示 ... */

      white-space: normal; /* 允许换行（默认就是 normal） */
      word-break: break-all; /* 长单词/数字也能断行，避免撑破 */
      overflow-wrap: break-word;
      line-height: 1.2; /* 行高，配合行数控制总高度 */
    }
  }
}
</style>
