import { onMounted, reactive, ref } from "vue";
import type { PaginationProps } from "@pureadmin/table";
import dayjs from "dayjs";
import { http } from "@/utils/http";

export function useHook() {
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
      width: 220,
      showOverflowTooltip: true
    },
    {
      label: "货品规格",
      prop: "productSpecNo",
      width: 120,
      align: "left"
    },

    {
      label: "主单位",
      prop: "productBaseUomName",
      width: 90,

      align: "left"
    },
    {
      label: "订货量",
      prop: "transQty",
      width: 90,

      align: "left"
    },

    {
      label: "单价",
      prop: "price",
      align: "left",
      width: 120

      // formatter: row => {
      //   if (row.isWeigh) {
      //     return row.price + "/" + row.productBaseUomName; //如果是称重的,价格是基准单位的价格
      //   } else {
      //     return row.price + "/" + row.transUomName; //如果不是称重的,价格是订货单位的价格
      //   }
      // }
    },
    {
      label: "分拣量",
      align: "left",
      width: 90,
      prop: "sortCount"
    },
    {
      label: "操作",
      width: 100,
      slot: "operation"
    }
  ];
  // const start_date = dayjs().subtract(7, 'day').format("YYYY-MM-DD")
  const start_date = dayjs().format("YYYY-MM-DD");
  const end_date = dayjs().add(1, "day").format("YYYY-MM-DD");
  const form = reactive({
    date: [start_date, end_date]
  });
  const pagination = reactive<PaginationProps>({
    total: 0,
    pageSize: 20,
    currentPage: 1,
    size: "small"
  });
  const loading = ref(false);
  const list_data = ref([]);
  onMounted(() => {
    onSearch();
  });

  const onSearch = async () => {
    loading.value = true;
    const { data } = await http.get<any, any>("/ordersale/listGoods", {
      params: {
        startDate: form.date ? form.date[0] : "",
        endDate: form.date ? form.date[1] : ""
      }
    });
    list_data.value = data;
    loading.value = false;
  };

  return {
    columns,
    onSearch,
    loading,
    list_data,
    pagination,
    form
  };
}
