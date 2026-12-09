import { useDetail } from "@/utils/routerskip";
import { onMounted, reactive, ref } from "vue";
import { http } from "@/utils/http";

export function useHook() {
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
      width: 60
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
      label: "主单位",
      prop: "productBaseUomName",
      width: "120",
      align: "center"
    },
    {
      label: "订货量",
      prop: "transQty",
      align: "center",
      width: "120",

      showOverflowTooltip: true
    },

    {
      label: "日期",
      prop: "bizDate",
      width: "160",

      align: "center"
    },

    {
      label: "分拣量",
      align: "center",

      width: "120",

      formatter: row => {
        if (row.finishTime) {
          if (row.isWeigh) {
            if (row.hasDoubleUnit) {
              return (
                row.actualQuantity +
                row.transUomName +
                row.actualWeight +
                row.productBaseUomName
              );
            } else {
              return row.actualWeight + row.productBaseUomName;
            }
          } else {
            return row.actualQuantity;
          }
        }
      }
    },
    // {
    //   label: "打印次数",
    //   prop: "printCount",
    //   width: "160",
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
  const onSearch = async () => {
    loading.value = true;
    const { data } = await http.get<any, any>("/ordersale/listGoodsDetail", {
      params: {
        list_item_ids: list_item_ids
        // startDate: dateRange[0],
        // endDate: dateRange[1],
      }
    });
    list_data.value = data;
    loading.value = false;
  };
  return {
    columns,
    onSearch,
    loading,
    list_data
  };
}
