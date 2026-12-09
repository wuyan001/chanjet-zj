import { RoleTags } from "@/utils/constants";
import Pause from "@/assets/svg/pause.svg?component";
// import User from "@/assets/user.jpg"
export default {
  path: "/sys",
  redirect: "/sys/useradmin",
  meta: {
    icon: "ep:folder-remove",
    title: "企业管理",
    rank: 99
  },
  children: [
    {
      path: "/sys/useradmin",
      name: "UserAdmin",
      component: () => import("@/views/sys/useradmin.vue"),
      meta: {
        title: "客户账号",
        icon: "ep:document-remove",
        roles: [RoleTags.LANS],
        showParent: true
      }
    },
    {
      path: "/sys/admin/:adminId",
      name: "AdminInfo",
      component: () => import("@/views/sys/admininfo.vue"),
      meta: {
        title: "账号详情",
        showLink: false,
        roles: [RoleTags.LANS],
        activePath: "/sys/useradmin"
      }
    },
    {
      path: "/sys2/home",
      name: "SysHome",
      component: () => import("@/views/sys2/home.vue"),
      meta: {
        title: "客户账号2",
        icon: "ep:document-remove",
        // icon: Pause,
        // icon: User,
        roles: [RoleTags.LANS],
        showParent: true
      }
    },
    {
      path: "/sys2/hycedit/:adminId",
      name: "HycInfoEdit",
      component: () => import("@/views/sys2/hycinfoedit.vue"),
      meta: {
        title: "账号编辑",
        showLink: false,

        activePath: "/sys/home"
      }
    }
  ]
} satisfies RouteConfigsTable;
