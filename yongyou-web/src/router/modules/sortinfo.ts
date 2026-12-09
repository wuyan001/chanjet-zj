import { RoleTags } from "@/utils/constants";

export default {
  path: "/sortinfo",
  redirect: "/info/path",
  meta: {
    icon: "streamline-ultimate:archive-books-bold",
    title: "分拣",
    rank: 4
  },
  children: [
    // {
    //   path: "/info/worker",
    //   name: "SortWorker",
    //   component: () => import("@/views/info/sortworker.vue"),
    //   meta: {
    //     title: "人员管理",
    //     icon: "octicon:people-24",
    //     showParent:true,
    //     roles: [RoleTags.ADMIN],
    //
    //   }
    // },
    {
      path: "/info/path",
      name: "SortHome",
      component: () => import("@/views/info/org/sorthome.vue"),
      meta: {
        title: "配送线路",
        icon: "lucide:map-pin",
        roles: [RoleTags.ADMIN]
      }
    }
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
