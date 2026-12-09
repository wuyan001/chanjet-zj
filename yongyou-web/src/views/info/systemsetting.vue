<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import { ElMessage, ElMessageBox, type FormInstance } from "element-plus";
import { http } from "@/utils/http";
import { message } from "@/utils/message";

defineOptions({
  name: "SystemSetting"
});

const formRef = ref<FormInstance>();
const loading = ref(false);
// const setting = reactive({
//   // 单据同步设置
//   autoSyncOrder: true
// });
const setting2 = ref({
  autoSyncOrder: false,
  openDoubleUnit: false,
  id: null
});
onMounted(() => {
  onSearch();
});
const onSearch = () => {
  loading.value = true;
  http
    .get<any, any>("/systemSetting/getSystemSetting")
    .then(res => {
      if (res.code == 200) {
        setting2.value = res.data;
      }
    })
    .finally(() => {
      loading.value = false;
    });
};

/** 保存设置 */
async function handleSave(msg = "保存成功") {
  loading.value = true;
  try {
    http
      .post<any, any>("/systemSetting/saveOrUpdate", { data: setting2.value })
      .then(res => {
        if (res.code == 200) {
          setting2.value.id = res.data;
          message(msg, { type: "success" });
        } else {
          onSearch();
        }
      });
  } catch {
    message("保存失败，请重试", { type: "error" });
    onSearch();
  } finally {
    loading.value = false;
  }
}

/** 重置为默认值 */
function handleReset() {
  ElMessageBox.confirm("是否重置为默认设置？", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消"
  }).then(() => {
    //resetFields--无效
    // formRef.value.resetFields();
    setting2.value.autoSyncOrder = false;
    setting2.value.openDoubleUnit = false;
    handleSave("重置成功");
  });
}
</script>

<template>
  <div class="system-setting-container">
    <el-card shadow="never" class="setting-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">系统设置</span>
          <span class="card-desc">配置系统运行参数与同步策略</span>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="setting2"
        label-width="160px"
        label-position="right"
        class="setting-form"
      >
        <!-- 单据同步设置 -->
        <el-divider content-position="left"> 单据同步设置 </el-divider>

        <el-form-item label="自动同步单据" prop="autoSyncOrder">
          <el-switch v-model="setting2.autoSyncOrder" />
          <span class="form-tip">
            开启后当单据内所有品种的分拣数量均已录入，系统将自动同步至畅捷通
          </span>
        </el-form-item>

        <!-- 单据同步设置 -->
        <el-divider content-position="left"> 双单位设置 </el-divider>

        <el-form-item label="启用双单位" prop="openDoubleUnit">
          <el-switch v-model="setting2.openDoubleUnit" />
          <span class="form-tip">
            开启后当货品启用多计量后,分拣软件和回传畅捷通都将携带多计量信息
          </span>
        </el-form-item>
      </el-form>

      <!-- 底部操作栏 -->
      <div class="setting-footer">
        <el-button @click="handleReset">重置默认</el-button>
        <el-button type="primary" :loading="loading" @click="handleSave()">
          保存设置
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.system-setting-container {
  height: 100%;
  padding: 16px;
  background: #f5f7fa;
  overflow-y: auto;
}

.setting-card {
  max-width: 800px;

  .card-header {
    display: flex;
    flex-direction: column;
    gap: 4px;

    .card-title {
      font-size: 18px;
      font-weight: 600;
      color: #303133;
    }

    .card-desc {
      font-size: 13px;
      color: #909399;
    }
  }
}

.setting-form {
  padding: 0 16px;
}

.form-tip {
  margin-left: 12px;
  font-size: 12px;
  color: #909399;
}

.setting-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 0 0;
  border-top: 1px solid #ebeef5;
  margin-top: 8px;
}
</style>
