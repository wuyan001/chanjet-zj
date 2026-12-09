import { RoleTags } from "@/utils/constants";

export default {
  path: "/userinfo",
  redirect: "/info/worker",
  meta: {
    icon: "streamline-ultimate:archive-books-bold",
    title: "资源",
    rank: 5
  },
  children: [
    {
      path: "/info/worker",
      name: "SortWorker",
      component: () => import("@/views/info/sortworker.vue"),
      meta: {
        title: "人员管理",
        icon: "octicon:people-24",
        roles: [RoleTags.ADMIN]
      }
    }
    // {
    //   path: "/info/system",
    //   name: "SystemSetting",
    //   component: () => import("@/views/info/systemsetting.vue"),
    //   meta: {
    //     title: "系统设置",
    //     icon: "octicon:people-24",
    //     roles: [RoleTags.ADMIN]
    //   }
    // }
    // {
    //   path: "/info/path",
    //   name: "OrgPath",
    //   component: () => import("@/views/info/org/orgpath.vue"),
    //   meta: {
    //     title: "分拣路线",
    //     icon: "lucide:map-pin",
    //     roles: [RoleTags.ADMIN],
    //
    //   }
    // },
    // {
    //   path: "/info/org",
    //   name: "Org",
    //   component: () => import("@/views/info/org/org.vue"),
    //   meta: {
    //     title: "往来单位",
    //     icon: "game-icons:team-downgrade",
    //     showParent:true,
    //     roles: [RoleTags.ADMIN],
    //
    //   }
    // },
  ]
} satisfies RouteConfigsTable;
