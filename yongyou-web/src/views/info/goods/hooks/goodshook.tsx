import { onMounted, ref, reactive } from "vue";
import type { PaginationProps } from "@pureadmin/table";
import { http } from "@/utils/http";
import { message } from "@/utils/message";
import { RoleTags } from "@/utils/constants";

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
      prop: "name",
      label: "名称",
      width: 240,
      align: "left",
      showOverflowTooltip: true
    },
    {
      prop: "specNo",
      label: "规格",
      width: 180,
      showOverflowTooltip: true
    },
    {
      label: "类别",
      width: 120,
      prop: "parentName"
    },
    {
      label: "主计量",
      width: 100,
      prop: "baseUomName"
    },
    {
      label: "多计量",
      width: 90,
      prop: "isMultiUomEnabled",
      formatter: row => {
        if (!row.isMultiUomEnabled) return "否";
        return row.auxUomIsFloating ? "是(浮动)" : "是(固定)";
      }
    },
    {
      label: "辅计量",
      width: 100,
      prop: "auxUomName"
    },
    {
      label: "换算比例",
      width: 140,
      prop: "conversionRate",
      formatter: row => {
        if (row.isMultiUomEnabled && row.auxUomName && row.conversionRate) {
          return `1${row.auxUomName}=${row.conversionRate}${row.baseUomName || ""}`;
        }
        return "";
      }
    },
    {
      prop: "defaultWarehouseName",
      label: "默认仓库",
      width: 140
    },
    {
      prop: "baseUomRetailPrice",
      label: "主计量零售价",
      width: 130
    },
    {
      prop: "auxUomRetailPrice",
      label: "辅计量零售价",
      width: 130
    },
    {
      prop: "lotCtrlEnabled",
      label: "批次管理",
      width: 90,
      formatter: row => {
        if (row.lotCtrlEnabled) {
          return "是";
        } else {
          return "";
        }
      }
    },
    {
      prop: "taxRate",
      label: "税率",
      width: 160
    }
  ];
  onMounted(() => {
    onSearch();
  });
  const onSearch = async () => {
    loading.value = true;
    http
      .get<any, any>("/goods/list", {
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
          console.log("laile????????????????");
          message(res.data.msg, { type: "error" });
        }
      })
      .finally(() => (loading.value = false));
  };

  const onSearch2 = async () => {
    try {
      pagination.currentPage = 1; //进行复位
      loading.value = true;
      const { data, msg } = await http.get<any, any>("/goods/listSync", {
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
