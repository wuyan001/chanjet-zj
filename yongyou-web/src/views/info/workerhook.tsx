import { onMounted, ref, reactive, h } from "vue";
import type { PaginationProps } from "@pureadmin/table";
import { http } from "@/utils/http";
import editForm from "./add.vue";
import type { UserInfo } from "./types";
import { addDialog } from "@/components/ReDialog";
import { message } from "@/utils/message";
import { RoleTags } from "@/utils/constants";

export function useWorkerHook() {
  const list_data = ref([]);
  const loading = ref(false);
  const formRef = ref();
  const pagination = reactive<PaginationProps>({
    total: 0,
    pageSize: 20,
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
      prop: "nickname",
      label: "用户名",
      width: 240
    },
    {
      label: "角色",
      width: 240,
      formatter: row => {
        if (row.roles.includes(RoleTags.WORKER)) {
          return "分拣员";
        } else if (row.roles.includes(RoleTags.DRIVER)) {
          return "司机";
        } else if (row.roles.includes(RoleTags.ADMIN)) {
          return "管理员";
        } else {
          return "其他";
        }
      }
    },
    {
      prop: "username",
      label: "账号",
      width: 220
    },
    {
      label: "密码",
      width: 120,
      prop: "password"
    },
    {
      prop: "mobile",
      label: "手机号",
      width: 120
    },
    {
      slot: "operation",
      label: "操作",
      width: 120
    }
  ];
  onMounted(() => {
    onSearch();
  });
  const onSearch = async () => {
    loading.value = true;
    const { data } = await http.get<any, any>("/user/list", {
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
  function openDialog(title = "新增", row?: UserInfo) {
    addDialog({
      title: `${title}用户`,
      props: {
        formInline: {
          id: row?.id ?? 0,
          username: row?.username ?? "",
          nickname: row?.nickname ?? "",
          password: row?.password ?? "",
          mobile: row?.mobile ?? "",
          roles: row?.roles ?? ""
        }
      },
      width: "40%",
      draggable: true,
      fullscreenIcon: true,
      closeOnClickModal: true,
      contentRenderer: () => h(editForm, { ref: formRef }),
      beforeSure: (done, { options }) => {
        const FormRef = formRef.value.getRef();
        const curData = options.props.formInline as UserInfo;
        function chores() {
          http
            .post<any, any>("/user/saveOrUpdate", { data: curData })
            .then(res => {
              if (res.code == 200) {
                message(`您${title}了名称为${curData.nickname}的这条数据`, {
                  type: "success"
                });
                done(); // 关闭弹框
                onSearch(); // 刷新表格数据
              } else {
                message(res.msg, { type: "error" });
              }
            });
        }
        FormRef.validate(valid => {
          if (valid) {
            chores();
            // console.log("curData", curData);
          }
        });
      }
    });
  }

  return {
    columns,
    list_data,
    loading,
    pagination,
    onSearch,
    openDialog
  };
}
