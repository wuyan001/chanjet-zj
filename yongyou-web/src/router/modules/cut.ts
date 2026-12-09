import { RoleTags } from "@/utils/constants";

export default {
  path: "/cut/index",
  redirect: "/info/goods/list",
  meta: {
    icon: "svg-spinners:blocks-scale",
    title: "即时分割管理",
    rank: 2
  },
  children: [
    {
      path: "/cut/listin",
      name: "OtherIn",
      component: () => import("@/views/cut/listin.vue"),
      meta: {
        title: "分割品入库单",
        icon: "ep:document-remove",
        roles: [RoleTags.ADMIN]
      }
    },
    {
      path: "/cut/listout",
      name: "OtherOut",
      component: () => import("@/views/cut/listout.vue"),
      meta: {
        title: "被分割品出库单",
        icon: "ep:document-remove",
        roles: [RoleTags.ADMIN]
      }
    }
  ]
} satisfies RouteConfigsTable;
