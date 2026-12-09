import { useDetail } from "@/utils/routerskip";
import { onMounted, reactive, ref } from "vue";
import { http } from "@/utils/http";
import { convertFjColumn } from "@/utils/constants";

export function useGoodsDetailHook() {
  const { getParameter, initToDetail } = useDetail();
  const list_item_ids = getParameter.list_item_ids;
  const dateRange = getParameter.dateRange.split(",");
  initToDetail("query");
  console.log(list_item_ids, dateRange);
  const loading = ref(false);
  const list_data = ref([]);
  const columns: TableColumnList = [
    {
      type: "selection",
      width: 40,
      align: "left"
    },
    {
      type: "index",
      label: "序号",
      width: 60
    },
    {
      label: "客户名称",
      prop: "soldToCustName",
      width: 220,
      align: "left"
    },
    {
      label: "货品名称",
      prop: "productName",
      width: 220,
      align: "left"
    },
    {
      label: "订货单位",
      prop: "transUomName",
      width: 100,

      align: "left"
    },
    {
      label: "订货量",
      prop: "transQty",
      width: 100,
      align: "left",
      showOverflowTooltip: true
    },
    // {
    //   label: "辅单位",
    //   prop: "trans2UomName",
    //   width: 100,
    //   align: "left"
    // },
    // {
    //   label: "辅订货量",
    //   prop: "trans2Qty",
    //   width: 100,
    //   align: "left"
    // },

    {
      label: "日期",
      prop: "bizDate",
      width: 160,
      align: "left"
    },

    // {
    //   label: "分拣量",
    //   align: "left",
    //   width: 140,
    //   formatter: row => {
    //     if (row.finishTime) {
    //       return convertFjColumn(row);
    //     }
    //   }
    // },

    {
      label: "过称数量",
      width: 100,
      prop: "actualQuantity",
      align: "left"
    },
    {
      label: "过称重量",
      width: 100,
      prop: "actualWeight",
      align: "left"
    },
    // {
    //   label: "批号",
    //   width: 140,
    //   prop: "lotNo",
    //   showOverflowTooltip: true,
    //   align: "left"
    // },

    // {
    //   label: "打印次数",
    //   prop: "printCount",
    //   width: 100,
    //   align: "center"
    // },
    {
      label: "操作",
      width: 100,
      slot: "operation"
    }
  ];
  onMounted(() => {
    onSearch();
  });
  const form = reactive({
    customerName: ""
  });
  const onSearch = async () => {
    loading.value = true;
    const { data } = await http.get<any, any>("/ordersale/listGoodsDetail", {
      params: {
        list_item_ids: list_item_ids,
        customerName: form.customerName
        // startDate: dateRange[0],
        // endDate: dateRange[1],
      }
    });
    list_data.value = data;
    loading.value = false;
  };
  return {
    columns,
    form,
    onSearch,
    loading,
    list_data
  };
}
