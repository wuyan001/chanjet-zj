<script setup lang="ts">
import { ref, onMounted, nextTick } from "vue";
import { ElMessageBox, type FormInstance } from "element-plus";
import { Plus, Close } from "@element-plus/icons-vue";
import { http } from "@/utils/http";
import { message } from "@/utils/message";
import { handleTree } from "@/utils/tree";

defineOptions({
  name: "SystemSetting"
});

/** 类别树节点字段映射 */
const categoryTreeProps = {
  label: "name",
  children: "children"
};

/** 清洗接口返回的平铺类别数据: 过滤无效节点, parentCode 空串统一置为 null */
function normalizeCategoryList(list: any[]): any[] {
  return list
    .filter(item => item && item.code && item.name)
    .map(item => ({
      ...item,
      parentCode: item.parentCode === "" ? null : (item.parentCode ?? null)
    }));
}

/** 递归清理叶子节点的空 children 数组 */
function cleanEmptyChildren(nodes: any[]) {
  for (const node of nodes) {
    if (Array.isArray(node.children)) {
      if (node.children.length === 0) {
        delete node.children;
      } else {
        cleanEmptyChildren(node.children);
      }
    }
  }
}

/** 收集树中指定名称对应的节点 code */
function collectCodesByName(
  nodes: any[],
  names: string[],
  codes: string[] = []
): string[] {
  for (const node of nodes) {
    if (names.includes(node.name)) {
      codes.push(node.code);
    }
    if (node.children?.length) {
      collectCodesByName(node.children, names, codes);
    }
  }
  return codes;
}

/** 解析逗号分隔的货品类别配置为已选类别数组 */
function parseNeedGoodsTypes(str: string | null | undefined): string[] {
  if (!str) {
    return [];
  }
  return String(str)
    .split(/[，,]/)
    .map(item => item.trim())
    .filter(item => item !== "");
}

const formRef = ref<FormInstance>();
const loading = ref(false);
// const setting = reactive({
//   // 单据同步设置
//   autoSyncOrder: true
// });
const setting2 = ref({
  autoSyncOrder: false,
  openDoubleUnit: false,
  needGoodsTypes: "",
  pushDateType: 1,
  id: null
});

/** 已选类别名称(每个类别在 grid 中展示一个格子) */
const selectedGoodsTypes = ref<string[]>([]);

/** 类别选择弹窗 */
const categoryDialogVisible = ref(false);
const categoryLoading = ref(false);
const categoryLoadFailed = ref(false);
const categoryTree = ref<any[]>([]);
const categoryTreeRef = ref<any>();

onMounted(() => {
  onSearch();
});
const onSearch = () => {
  loading.value = true;
  http
    .get<any, any>("/systemSetting/getSystemSetting")
    .then(res => {
      if (res.code == 200) {
        const data = res.data ?? {};
        setting2.value = {
          ...data,
          needGoodsTypes: data.needGoodsTypes ?? "",
          pushDateType: Number(data.pushDateType) === 2 ? 2 : 1
        };
        selectedGoodsTypes.value = parseNeedGoodsTypes(data.needGoodsTypes);
      }
    })
    .finally(() => {
      loading.value = false;
    });
};

/** 打开类别选择弹窗 */
function openCategoryDialog() {
  categoryDialogVisible.value = true;
  loadCategoryTree();
}

/** 加载货品类别树 */
async function loadCategoryTree() {
  categoryLoading.value = true;
  categoryLoadFailed.value = false;
  try {
    const res = await http.get<any, any>("/category/list");
    if (res.code == 200) {
      const list = Array.isArray(res.data) ? res.data : [];
      const tree = handleTree(
        normalizeCategoryList(list),
        "code",
        "parentCode",
        "children"
      );

      cleanEmptyChildren(tree);
      categoryTree.value = tree;
      await nextTick();
      restoreCheckedKeys();
    } else {
      categoryTree.value = [];
      categoryLoadFailed.value = true;
      message(res.msg || "获取货品类别失败", { type: "error" });
    }
  } catch {
    categoryTree.value = [];
    categoryLoadFailed.value = true;
    message("获取货品类别失败，请重试", { type: "error" });
  } finally {
    categoryLoading.value = false;
  }
}

/** 按已选类别名称回显树勾选状态 */
function restoreCheckedKeys() {
  if (!categoryTreeRef.value) return;
  const codes = collectCodesByName(
    categoryTree.value,
    selectedGoodsTypes.value
  );
  categoryTreeRef.value.setCheckedKeys(codes);
}

/** 确认选择: 覆盖已选类别(半选的父级不保存) */
function confirmCategoryDialog() {
  const checkedNodes = categoryTreeRef.value?.getCheckedNodes() ?? [];
  const names = checkedNodes
    .map(node => node.name)
    .filter(name => name !== undefined && name !== null && name !== "");
  selectedGoodsTypes.value = Array.from(new Set(names));
  categoryDialogVisible.value = false;
}

/** 从已选类别中移除指定格子 */
function removeGoodsTypeCell(index: number) {
  selectedGoodsTypes.value.splice(index, 1);
}

/** 组装需要同步的货品类别: 过滤空白 + 去重(保留首次出现顺序) + 逗号拼接 */
function buildNeedGoodsTypes() {
  const names = selectedGoodsTypes.value
    .map(item => item.trim())
    .filter(item => item !== "");
  setting2.value.needGoodsTypes = Array.from(new Set(names)).join(",");
}

/** 保存设置 */
async function handleSave(msg = "保存成功") {
  buildNeedGoodsTypes();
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
    setting2.value.pushDateType = 1;
    selectedGoodsTypes.value = [];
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

        <!-- 单据创建日期设置 -->
        <el-divider content-position="left"> 单据创建日期设置 </el-divider>

        <el-form-item label="创建日期" prop="pushDateType">
          <el-radio-group v-model="setting2.pushDateType">
            <el-radio :value="1">默认(当天日期)</el-radio>
            <el-radio :value="2">第二天</el-radio>
          </el-radio-group>
        </el-form-item>

        <!-- 依据货品类别本地同步畅捷通商品 -->
        <el-divider content-position="left">
          依据货品类别本地同步畅捷通商品
        </el-divider>

        <el-form-item label="需要同步货品的类别">
          <div class="goods-type-wrapper">
            <div v-if="selectedGoodsTypes.length" class="goods-type-grid">
              <div
                v-for="(item, index) in selectedGoodsTypes"
                :key="`${item}-${index}`"
                class="goods-type-cell"
              >
                <span class="goods-type-name">{{ item }}</span>
                <el-button
                  class="goods-type-remove"
                  type="danger"
                  link
                  :icon="Close"
                  @click="removeGoodsTypeCell(index)"
                />
              </div>
            </div>
            <div class="goods-type-actions">
              <el-button
                type="primary"
                link
                :icon="Plus"
                @click="openCategoryDialog"
              >
                请选择
              </el-button>
            </div>
          </div>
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

    <!-- 货品类别选择弹窗 -->
    <el-dialog
      v-model="categoryDialogVisible"
      title="选择货品类别"
      width="420px"
      :close-on-click-modal="false"
    >
      <div v-loading="categoryLoading" class="category-dialog-body">
        <el-tree
          v-if="categoryTree.length"
          ref="categoryTreeRef"
          :data="categoryTree"
          show-checkbox
          node-key="code"
          :props="categoryTreeProps"
          default-expand-all
        />
        <div v-else-if="!categoryLoading" class="category-dialog-empty">
          <span>{{
            categoryLoadFailed ? "加载失败" : "暂无货品类别数据"
          }}</span>
          <el-button
            v-if="categoryLoadFailed"
            type="primary"
            link
            @click="loadCategoryTree"
          >
            重新加载
          </el-button>
        </div>
      </div>
      <template #footer>
        <el-button @click="categoryDialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          :disabled="categoryLoading"
          @click="confirmCategoryDialog"
        >
          确定
        </el-button>
      </template>
    </el-dialog>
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

.goods-type-wrapper {
  width: 100%;
  min-width: 0;
}

.goods-type-grid {
  display: grid;
  grid-auto-flow: column;
  grid-auto-columns: minmax(120px, 1fr);
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 4px;

  .goods-type-cell {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 4px;
    height: 32px;
    padding: 0 8px;
    background: #f0f2f5;
    border-radius: 4px;
    box-sizing: border-box;
  }

  .goods-type-name {
    flex: 1;
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    font-size: 13px;
    color: #303133;
  }

  .goods-type-remove {
    flex-shrink: 0;
  }
}

.goods-type-actions {
  margin-top: 4px;
}

.category-dialog-body {
  min-height: 160px;
  max-height: 360px;
  overflow-y: auto;
}

.category-dialog-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  height: 160px;
  font-size: 13px;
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
