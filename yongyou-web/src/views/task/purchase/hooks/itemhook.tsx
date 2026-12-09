import { onMounted, ref } from "vue";
import { http } from "@/utils/http";
import { useDetail } from "@/utils/routerskip";
import { message } from "@/utils/message";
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
    // {
    //   label: "主单位",
    //   prop: "productBaseUomName",
    //   align: "left",
    // },
    {
      label: "订货单位",
      width: 100,
      prop: "transUomName",
      align: "left"
    },
    {
      label: "订货量",
      prop: "transQty",
      width: 100,
      align: "left"
    },
    {
      label: "单价",
      width: 100,

      align: "left",
      formatter: row => row.price + "/" + row.transUomName
    },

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
    {
      label: "单件皮重",
      width: 100,
      prop: "singleTareWeight",
      align: "left",
      formatter: row => {
        if (row.singleTareWeight > 0) {
          return row.singleTareWeight;
        }
      }
    },
    {
      label: "批号",
      width: 140,
      prop: "lotNo",
      showOverflowTooltip: true,
      align: "left"
    },
    {
      label: "仓库",
      width: 160,
      prop: "warehouseName",
      showOverflowTooltip: true,
      align: "left"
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
    const { data } = await http.get<any, any>("/purchase/getById", {
      params: {
        orderId: orderId
      }
    });
    order.value = data;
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
