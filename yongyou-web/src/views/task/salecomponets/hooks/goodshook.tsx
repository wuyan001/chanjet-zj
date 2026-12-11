import { onMounted, reactive, ref } from "vue";
import type { PaginationProps } from "@pureadmin/table";
import dayjs from "dayjs";
import { http } from "@/utils/http";
import { convertFjColumn } from "@/utils/constants";

export function useGoodsHook() {
  const columns: TableColumnList = [
    {
      type: "index",
      label: "序号",
      width: 60
    },
    {
      label: "货品编码",
      prop: "productCode",
      align: "left",
      width: 100,
      showOverflowTooltip: true
    },
    {
      label: "货品名称",
      prop: "productName",
      align: "left",
      width: 220,
      showOverflowTooltip: true
    },
    {
      label: "规格",
      prop: "productSpecNo",
      width: 90,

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
      width: 100,

      prop: "transQty",
      align: "left"
    },
    // {
    //   label: "辅单位",
    //   width: 100,
    //   prop: "trans2UomName",
    //   align: "left"
    // },
    // {
    //   label: "辅订货量",
    //   prop: "trans2Qty",
    //   width: 100,
    //   align: "left"
    // },

    {
      label: "单价",
      // prop: "listPrice",
      width: 100,

      align: "left",
      formatter: row => row.price + "/" + row.transUomName

      // formatter: row => {
      //   if (row.isWeigh) {
      //     return row.price + "/" + row.productBaseUomName; //如果是称重的,价格是基准单位的价格
      //   } else {
      //     return row.price + "/" + row.transUomName; //如果不是称重的,价格是订货单位的价格
      //   }
      // }
    },

    // {
    //   label: "分拣量",
    //   align: "left",
    //   width: 140,
    //   prop: "actualInfo",
    //   formatter: row => {
    //     const actualInfo = convertFjColumn(row);
    //     row.actualInfo = actualInfo;
    //     return actualInfo;
    //   }
    // },

    {
      label: "过称重量",
      width: 100,
      prop: "actualWeight",
      align: "left",
      formatter: row => {
        if (row.actualWeight == 0.0) {
          return "";
        } else {
          return row.actualWeight;
        }
      }
    },
    {
      label: "分拣进度",
      width: 80,
      prop: "progress",
      align: "left"
    },
    {
      label: "过称数量",
      width: 100,
      prop: "actualQuantity",
      align: "left",
      formatter: row => {
        if (row.actualQuantity == 0.0) {
          return "";
        } else {
          return row.actualQuantity;
        }
      }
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
    date: [start_date, end_date],
    productName: "",
    soldToCustName: "",
    pathName: "",
    warehouseName: ""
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
        endDate: form.date ? form.date[1] : "",
        productName: form.productName,
        soldToCustName: form.soldToCustName,
        pathName: form.pathName,
        warehouseName: form.warehouseName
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
