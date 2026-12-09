import { onMounted, ref } from "vue";

import { http } from "@/utils/http";
import { useDetail } from "@/utils/routerskip";

export function useOrderItemHook() {
  const { getParameter, initToDetail } = useDetail();
  const orderId = getParameter.orderId;
  initToDetail("params");

  const columns: TableColumnList = [
    {
      type: "index",
      label: "序号",
      width: 60
    },
    {
      label: "货品名称",
      prop: "productName",
      align: "left",
      width: 180,
      showOverflowTooltip: true
    },
    {
      label: "货品规格",
      prop: "productSpecNo",
      width: 120,
      showOverflowTooltip: true,
      align: "left"
    },

    {
      label: "单位",
      width: 100,
      prop: "unit",
      align: "left"
    },
    {
      label: "实收量",
      prop: "quantity",
      width: 100,
      align: "left"
    },

    {
      label: "分拣量",
      align: "left",
      width: 140,
      prop: "actualQuantity",
      formatter: row => {
        if (row.finishTime) {
          return row.actualQuantity;
        }
      }
    }
  ];

  const loading = ref(false);
  const list_data = ref([]);
  const order = ref<any>({});
  onMounted(() => {
    onSearch();
  });

  const onSearch = async () => {
    loading.value = true;
    const { data } = await http.get<any, any>("/xcx/arrival/getById", {
      params: {
        orderId: orderId
      }
    });
    order.value = data;
    data.list_items.forEach(item => {
      if (item.settleCount == null) {
        if (item.isWeigh) {
          item.settleCount = item.actualWeight;
        } else {
          item.settleCount = item.actualQuantity;
        }
      }
    });
    list_data.value = data.list_items;
    loading.value = false;
  };

  return {
    columns,
    onSearch,
    loading,
    list_data
  };
}
