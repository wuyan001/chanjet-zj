<script setup lang="ts">
import { deviceDetection } from "@pureadmin/utils";
import { getCurrentInstance, onMounted, onUnmounted, reactive, ref } from "vue";
import AMapLoader from "@amap/amap-jsapi-loader";
import Sortable from "sortablejs";
import { http } from "@/utils/http";
import { message } from "@/utils/message";
import Org from "@/views/info/org/components/org.vue";

const props = defineProps([
  "pathname",
  "total_cust_ids",
  "total_order_count",
  "pathName"
]);
const emit = defineEmits(["close", "surecallback"]);
const mapSet = reactive({
  loading: deviceDetection() ? false : true
});
let map: {};
let polyline: {};
const fade = ref(false);

const instance = getCurrentInstance();
// 地图创建完成(动画关闭)
const complete = (): void => {
  if (map) {
    map.on("complete", () => {
      mapSet.loading = false;
      if (list_orgs.value.length > 0) {
        addMarker();
      }
    });
  }
};
const listRef = ref(null);

onMounted(() => {
  fade.value = true;
  //1.初始化地图
  initMap();
  //2.给客户进行排序侦听
  addListen();
  //1.查询客户
  onSearch();
});
const loading = ref(false);
const list_orgs = ref([
  { id: 1, name: "zs" },
  { id: 2, name: "ls" }
]);
const onSearch = () => {
  loading.value = true;
  http
    .get<any, any>("/org/listByIds", {
      params: {
        orgIds: props.total_cust_ids
      }
    })
    .then(res => {
      if (res.code == 200) {
        list_orgs.value = res.data;
        if (map) {
          addMarker();
        }
      } else {
        message(res.msg, { type: "error" });
      }
    })
    .finally(() => (loading.value = false));
};
const addListen = () => {
  if (listRef.value) {
    Sortable.create(listRef.value, {
      animation: 150, // 拖拽动画
      ghostClass: "sortable-ghost", // 拖拽时的样式类
      onEnd(event) {
        // 拖拽结束后更新数据顺序
        const { oldIndex, newIndex } = event;
        if (oldIndex === undefined || newIndex === undefined) return;

        // 使用数组 splice 重新排序
        const movedItem = list_orgs.value.splice(oldIndex, 1)[0];
        list_orgs.value.splice(newIndex, 0, movedItem);

        list_orgs.value.forEach((item, index) => {
          item.index2 = index + 1;
        });
        //然后重新渲染地图
        clearMarker();
        addMarker();
        // map.clear()
        // addMarker()
      }
    });
  }
};
const initMap = () => {
  if (!instance) return;
  const { MapConfigure } = instance.appContext.config.globalProperties.$config;
  const { options } = MapConfigure;
  options.zoom = 14;
  window._AMapSecurityConfig = {
    securityJsCode: MapConfigure.amapCode
  };

  AMapLoader.load({
    key: MapConfigure.amapKey,
    version: "2.0",
    plugins: ["AMap.MarkerCluster"]
  })
    .then(AMap => {
      // 创建地图实例
      map = new AMap.Map(instance.refs.mapview, options);
      complete();
    })
    .catch(e => {
      mapSet.loading = false;
      throw "地图加载失败，请重新加载";
    });
};
var markers = [];
const mapPath = [];
const addMarker = () => {
  if (map) {
    //折线处理
    if (polyline) {
      map.remove(polyline);
      polyline = null; // 避免残留引用
    }
    list_orgs.value.forEach(item => {
      item.marker_position = null; //进行复位
    });
    mapPath.splice(0, mapPath.length);
    //只过滤有定位的
    list_orgs.value
      .filter(item => item.lnglat)
      .forEach((item, index) => {
        const lnglat = item.lnglat.split(",");
        mapPath.push(new AMap.LngLat(lnglat[0], lnglat[1]));
        item.marker_position = index; //定义一个marker的顺序
        const marker = new AMap.Marker({
          position: [lnglat[0], lnglat[1]],
          // icon:"//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-red.png",
          title: item.name,
          anchor: "bottom-center",
          content: `
    <div  class="marker-container" style="position: relative; width: 51px; height: 70px;">
      <img  src="//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-red.png" style="width: 51px; height: 70px;" />
      <div style="position: absolute; top: 36%; left: 50%;
       border-radius: 50%;
       width: 30px;
       height: 30px;
       text-align: center;
       line-height: 30px;
       background-color: white;
       transform: translate(-50%, -50%); color: red; font-size: 16px;">
        ${item.index2 || 0}
      </div>
    </div>
  `
          // offset: new AMap.Pixel(-10, -10),
        });
        // const  text = new AMap.Text({
        //   text:"111",
        //   anchor:"center",
        //   draggable:true,
        //   cursor:"pointer",
        //   style:{
        //      "width":"40px",
        //     "height":"40px",
        //     "background-color":"white",
        //     "line-height":"40px",
        //     "text-align":"center",
        //     "border-radius":"50%",
        //
        //   },
        //   position:[lnglat[0],lnglat[1]]
        // })

        // 创建折线
        //创建 Polyline 实例
        // polyline = new AMap.Polyline({
        //   path: mapPath,
        //   strokeStyle: "dashed",
        //   isOutline: true,
        //   strokeWeight: 2, //线条宽度
        //   strokeColor: "#3366FF",
        //   lineJoin: "round", //折线拐点连接处样式
        //   lineCap: "round"
        // });

        map.add(marker);
        markers.push(marker);
        // map.add(polyline);
        // map.setFitView();
      });

    if (mapPath.length > 1) {
      // 创建折线
      //创建 Polyline 实例
      polyline = new AMap.Polyline({
        path: mapPath,
        strokeStyle: "dashed",
        isOutline: true,
        strokeWeight: 2, //线条宽度
        strokeColor: "#3366FF",
        lineJoin: "round", //折线拐点连接处样式
        lineCap: "round"
      });

      map.add(polyline);
      map.setFitView();
      // map.add(text)
    }
  }
};
const clearMarker = () => {
  if (map) {
    markers.forEach(item => {
      map.remove(item);
    });
    markers.splice(0, markers.length);
    markers = [];
  }
};
const close = () => {
  emit("close");
};
const surecallback = () => {
  loading.value = true;
  //先提交---然后再返回
  http
    .post<any, any>("/org/updateOrgIndex", {
      data: list_orgs.value
    })
    .then(res => {
      if (res.code == 200) {
        message("保存成功", { type: "success" });
        emit("surecallback");
      }
    })
    .finally(() => {
      loading.value = false;
    });
};
onUnmounted(() => {
  if (map) {
    // 销毁地图实例
    map.destroy();
  }
});
const handlerClick = org => {
  //找到对应的marker
  if (org.lnglat) {
    //从marker中找到
    const marker = markers[org.marker_position];
    console.log(marker);
    if (marker) {
      const originalContent = marker.getContent(); // 获取标记的 DOM 元素
      // 2. 添加动画类名（用正则或字符串替换）
      const animatedContent = originalContent.replace(
        '<div  class="marker-container',
        '<div  class="marker-container bounce-animation"'
      );

      // marker.setIcon("//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-default.png")
      // // 3. 更新 Marker 的 content
      console.log(animatedContent);
      marker.setContent(animatedContent);
      //  //  4. 动画结束后恢复原始内容
      setTimeout(() => {
        marker.setContent(originalContent);
      }, 4500); // 1秒后恢复（假设动画时长是1秒）
    }
  } else {
    message("当前单位没有进行定位", { type: "warning" });
  }
};
</script>

<template>
  <div class="container2 py-4 px-20" :class="{ fade }">
    <div class="content">
      <div class="h-[100%] flex flex-col">
        <div>
          <span>本线路已分配客户地图</span>
          <span class="float-right cursor-pointer" @click="close">关闭</span>
          <!--        <hr  style="border-color: red !important;"/>-->
          <hr style="margin: 4px" />
          <div class="py-4 w-full flex justify-between items-center">
            <div>
              <span>线路名称:&ensp;{{ pathname }}</span>
              <span style="margin-left: 40px"
                >客户数:&ensp;{{ total_cust_ids.split(",").length }}</span
              >
              <span style="margin-left: 40px"
                >订单:&ensp;{{ total_order_count }}</span
              >
            </div>
            <el-button
              type="primary"
              style="margin-right: 12px"
              @click="surecallback"
              >保存排序</el-button
            >
          </div>
        </div>
        <!--地图-->
        <div class="flex-1 flex">
          <div
            id="mapview"
            ref="mapview"
            v-loading="mapSet.loading"
            class="flex-1"
          />
          <div v-loading="loading" class="w-[240px]">
            <div ref="listRef" class="list-container">
              <div
                v-for="(item, index) in list_orgs"
                :key="item.id"
                class="list-item"
                :class="{ nolnglat: !item.lnglat }"
                @click="handlerClick(item)"
              >
                <span class="mr-2 font-bold">{{ item.index2 }}</span>
                <span> {{ item.name }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
#mapview {
  height: 100%;
}

.container2 {
  width: 100vw;
  height: 100%;
  background: rgba(141, 139, 139, 0.5);
  position: fixed;
  top: 0;
  left: 0;
  z-index: 4000;
  opacity: 0;
  transition: opacity 0.5s ease-in-out;

  .content {
    background: white;
    height: 100%;
    padding: 12px;
  }
  &.fade {
    opacity: 1;
  }
}

.list-container {
  width: 100%;
}

.list-item {
  padding: 10px;
  margin: 0 5px 5px;
  background: #f0f0f0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  cursor: move;
  &.nolnglat {
    background: #ea8383;
  }
}

.sortable-ghost {
  opacity: 0.5;
  background: #ccc;
}

/* 定义跳动动画 */
@keyframes bounce {
  0%,
  100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-30px);
  }
}
//因为这里使用了scoped,样式会增加hash值
//地图是canvas的,动态添加的---地图上元素写上了bounce-animation样式---是原始样式,没有增加hash值的
//但是编译器编译后的bounce-animation是增加了hash值的---所以这个样式是不生效的
//所以使用deep,告诉编译器,bounce-animation这个样式,不要使用scoped的hash值
:deep(.bounce-animation) {
  animation: bounce 1.5s ease-in-out 3; /* 跳动3次，每次0.5秒 */
}

//.bounce-animation {
//  animation: bounce 1.5s   ease-in-out 3; /* 跳动3次，每次0.5秒 */
//}
</style>
