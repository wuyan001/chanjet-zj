import { RoleTags } from "@/utils/constants";

export default {
  path: "/setting",
  redirect: "/info/system",
  meta: {
    icon: "streamline-ultimate:archive-books-bold",
    title: "系统设置",
    rank: 99
  },
  children: [
    {
      path: "/info/system",
      name: "SystemSetting",
      component: () => import("@/views/info/systemsetting.vue"),
      meta: {
        title: "系统设置",
        icon: "octicon:people-24",
        roles: [RoleTags.ADMIN]
      }
    }
  ]
} satisfies RouteConfigsTable;
