import { onMounted, ref, reactive } from "vue";
import type { PaginationProps } from "@pureadmin/table";
import { http } from "@/utils/http";
import { message } from "@/utils/message";

export function useHook() {
  const list_data = ref([]);
  const loading = ref(false);
  const pagination = reactive<PaginationProps>({
    total: 0,
    pageSize: 100,
    pageSizes: [100, 200, 300, 400],
    currentPage: 1,
    size: "small"
  });
  const columns: TableColumnList = [
    {
      type: "index",
      width: 80,
      label: "序号"
    },
    {
      prop: "productCode",
      label: "货品编码",
      width: 160
    },
    {
      prop: "productName",
      label: "货品名称",
      width: 240,
      align: "left",
      showOverflowTooltip: true
    },
    {
      prop: "spec",
      label: "规格",
      width: 180,
      showOverflowTooltip: true
    },
    {
      label: "单位",
      width: 120,
      prop: "unitName"
    },
    {
      label: "客户名称",
      width: 120,
      prop: "customerName"
    },

    {
      prop: "customerCode",
      label: "客户编码",
      width: 160
    },
    {
      prop: "transactionPrice",
      label: "成交价",
      width: 160
    },
    {
      prop: "chanjetUpdateTime",
      label: "chanjet更新时间",
      width: 160
    }
  ];
  onMounted(() => {
    onSearch();
  });
  const onSearch = async () => {
    loading.value = true;
    http
      .get<any, any>("/custprice/list", {
        params: {
          currentPage: pagination.currentPage,
          pageSize: pagination.pageSize
        }
      })
      .then(res => {
        if (res.code == 200) {
          pagination.total = res.data.total;
          pagination.pageSize = res.data.size;
          list_data.value = res.data.records;
        } else {
          message(res.data.msg, { type: "error" });
        }
      })
      .finally(() => (loading.value = false));
  };

  const onSearch2 = async () => {
    try {
      pagination.currentPage = 1; //进行复位
      loading.value = true;
      const { data, msg } = await http.get<any, any>("/custprice/listSync", {
        params: {
          currentPage: pagination.currentPage,
          pageSize: pagination.pageSize
        }
      });
      if (msg) {
        message(msg, { type: "error" });
      }
      pagination.total = data.total;
      pagination.pageSize = data.size;
      list_data.value = data.records;
      loading.value = false;
    } finally {
      loading.value = false;
    }
  };

  return {
    columns,
    list_data,
    loading,
    pagination,
    onSearch,
    onSearch2
  };
}
