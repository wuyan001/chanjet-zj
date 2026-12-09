<script setup lang="ts">
import {
  reactive,
  getCurrentInstance,
  onBeforeMount,
  toRaw,
  onUnmounted,
  onMounted,
  ref
} from "vue";
import { deviceDetection } from "@pureadmin/utils";
import AMapLoader from "@amap/amap-jsapi-loader";
const props = defineProps(["lnglat", "show", "title"]);

console.log(props.lnglat);
let map: {};
let auto: {};
var placeSearch: {};
const keyword = ref("");
const list_pois = ref([]);
const select_poi = ref({});
const instance = getCurrentInstance();

const mapSet = reactive({
  loading: deviceDetection() ? false : true
});

// 地图创建完成(动画关闭)
const complete = (): void => {
  if (map) {
    map.on("complete", () => {
      mapSet.loading = false;
    });
  }
};

onMounted(() => {
  fade.value = true;
  if (!instance) return;
  const { MapConfigure } = instance.appContext.config.globalProperties.$config;
  const { options } = MapConfigure;
  options.zoom = "11";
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

      const autoOptions = {
        // input: "tipinput",
        input: instance.refs.tipinput
      };
      AMap.plugin(["AMap.PlaceSearch", "AMap.AutoComplete"], function () {
        auto = new AMap.AutoComplete(autoOptions);
      });
      placeSearch = new AMap.PlaceSearch({
        map: map,
        pageSize: 10, // 单页显示结果条数
        pageIndex: 1, // 页码
        autoFitView: true // 是否自动调整地图视野使绘制的 Marker点都处于视口的可见范围
      });
      // 为marker注册点击事件
      placeSearch.on("markerClick", function (e) {
        // 根据点击marker进行下一步
        console.log(e);
        // select_poi.value = [e.event.lnglat.lng,e.event.lnglat.lat]
        select_poi.value = {
          address: e.data.name,
          lnglat: [e.event.lnglat.lng, e.event.lnglat.lat]
        };
      });
      complete();
    })
    .catch(e => {
      mapSet.loading = false;
      console.log(e);
      throw "地图加载失败，请重新加载";
    });
});
onUnmounted(() => {
  if (map) {
    // 销毁地图实例
    map.destroy();
  }
});

const change = query => {
  auto.search(query, (status, result) => {
    if (status === "complete") {
      console.log("推荐结果:", result.tips);
      list_pois.value = result.tips;
    }
  });
};
const selectpoi = keyword => {
  //进行标记
  //先查找到对应的poi
  const poi = list_pois.value.find(poi => poi.name === keyword);
  console.log("gaga", poi);
  select_poi.value = {
    name: poi.name,
    lnglat: [poi.location.lng, poi.location.lat]
  };
  // console.log(select_poi.value)
  placeSearch.setCity(poi.adcode);
  placeSearch.search(poi.name); //关键字查询查询
};
// defineExpose({select_poi})
const emit = defineEmits(["sure", "close"]);
const sure = () => {
  emit("sure", select_poi.value);
};
const fade = ref(false);
</script>

<template>
  <div class="container2" :class="{ fade }">
    <div class="bg-white p-2 flex justify-between items-center">
      <span class="text-2xl font-bold">{{ title }}</span>
      <span class="cursor-pointer font-bold" @click="$emit('close')">关闭</span>
    </div>
    <div class="inputfloat">
      <el-select
        v-model="keyword"
        filterable
        reserve-keyword
        placeholder="请输入地址"
        remote
        :remote-method="change"
        style="width: 240px; z-index: 5000 !important"
        @change="selectpoi"
      >
        <el-option
          v-for="(item, index) in list_pois"
          :key="index"
          :label="item.name"
          :value="item.name"
        />
      </el-select>
      <el-button type="primary" style="margin-left: 20px" @click="sure"
        >保存</el-button
      >
    </div>
    <div
      id="mapview"
      ref="mapview"
      v-loading="mapSet.loading"
      style="z-index: 300"
    />
  </div>
</template>

<style lang="scss" scoped>
#mapview {
  height: 60vh;
}
.container2 {
  position: fixed;
  left: 50%;
  top: 50%;
  width: 50%;
  transform: translate(-50%, -50%);
  z-index: 300;
  overflow: hidden;
  opacity: 0;
  &.fade {
    opacity: 1;
    transition: all 1s ease-in-out;
  }

  .inputfloat {
    position: absolute;
    top: 60px;
    left: 30px;
    height: 300px;
    display: flex;
    z-index: 5000;
  }
}
:deep(.amap-marker-label) {
  border: none !important;
}
</style>
