import { onMounted, reactive, ref } from "vue";
import { http } from "@/utils/http";
import type { PaginationProps } from "@pureadmin/table";

export function useHook() {
  const loading = ref(false);
  const list_data = ref([]);

  const columns: TableColumnList = [
    // {
    //   type: "selection",
    //   width: 60
    // },
    {
      type: "index",
      label: "序号",
      width: 60
    },
    {
      label: "物料",
      prop: "productName",
      width: "220",
      align: "center"
    },
    {
      label: "批号",
      align: "center",
      prop: "lotNo",
      width: "180"
    },
    {
      label: "主计量单位",
      prop: "baseUomName",
      align: "center",
      width: "160"
    },
    {
      label: "现存量(主)",
      prop: "baseOnHandQty",
      width: "160",
      align: "center"
    },
    {
      label: "现存量(主/余)",
      prop: "remainBaseOnHandQty",
      width: "160",
      align: "center"
    },
    {
      label: "辅计量单位",
      prop: "auxUomName",
      width: "160",
      align: "center"
    },

    {
      label: "现存量(辅)",
      width: "160",
      align: "center",
      prop: "auxOnHandQty"
    },

    {
      label: "现存量(辅/余)",
      width: "160",
      align: "center",
      prop: "remainAuxOnHandQty"
    }
  ];
  const pagination = reactive<PaginationProps>({
    total: 0,
    pageSize: 100,
    pageSizes: [100, 200, 300, 400],
    currentPage: 1,
    size: "small"
  });

  onMounted(() => {
    onSearch();
  });
  const onSearch = async () => {
    loading.value = true;
    const { data } = await http.get<any, any>("/storage/list", {
      params: {
        currentPage: pagination.currentPage,
        pageSize: pagination.pageSize
      }
    });
    pagination.total = data.total;
    pagination.pageSize = data.size;
    list_data.value = data.records;
    loading.value = false;
  };

  return {
    columns,
    onSearch,
    loading,
    pagination,
    list_data
  };
}
