<template>
  <div class="p-2 biz-page">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="变体形式" prop="variantForm">
              <el-input v-model="queryParams.variantForm" placeholder="请输入变体形式" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="还原标准形式" prop="standardForm">
              <el-input v-model="queryParams.standardForm" placeholder="请输入还原标准形式" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
              <el-button icon="Refresh" @click="resetQuery">重置</el-button>
            </el-form-item>
</el-form>
        </el-card>
      </div>
    </transition>

    <el-card shadow="never">
      <template #header>
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:variantMap:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:variantMap:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:variantMap:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['business:variantMap:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="variantMapList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="映射ID" align="center" prop="mapId" v-if="true" show-overflow-tooltip/>
        <el-table-column label="变体形式" align="center" prop="variantForm" show-overflow-tooltip/>
        <el-table-column label="还原标准形式" align="center" prop="standardForm" show-overflow-tooltip/>
        <el-table-column label="种类" align="center" prop="kind" show-overflow-tooltip :formatter="(_r, _c, v) => bizFmt('variantKind', v)"/>
        <el-table-column label="创建时间" align="center" prop="createdAt" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.createdAt, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right"  class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:variantMap:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:variantMap:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改变体映射对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="variantMapFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="变体形式" prop="variantForm">
          <el-input v-model="form.variantForm" placeholder="请输入变体形式" />
        </el-form-item>
        <el-form-item label="还原标准形式" prop="standardForm">
          <el-input v-model="form.standardForm" placeholder="请输入还原标准形式" />
        </el-form-item>
        <el-form-item label="种类" prop="kind">
          <el-select v-model="form.kind" placeholder="请选择种类" clearable>
            <el-option v-for="o in bizOpt('variantKind')" :key="String(o.value)" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="VariantMap" lang="ts">
import { listVariantMap, getVariantMap, delVariantMap, addVariantMap, updateVariantMap } from '@/api/business/variantMap';
import { bizOpt, bizFmt } from '@/views/business/biz-ui';
import { VariantMapVO, VariantMapQuery, VariantMapForm } from '@/api/business/variantMap/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const variantMapList = ref<VariantMapVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const variantMapFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: VariantMapForm = {
  mapId: undefined,
  variantForm: undefined,
  standardForm: undefined,
  kind: undefined,
  createdAt: undefined,
  updatedAt: undefined,
  deleted: undefined
}
const data = reactive<PageData<VariantMapForm, VariantMapQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    variantForm: undefined,
    standardForm: undefined,
    kind: undefined,
    createdAt: undefined,
    updatedAt: undefined,
    deleted: undefined,
    params: {
    }
  },
  rules: {
    mapId: [
      { required: true, message: "映射ID不能为空", trigger: "blur" }
    ],
    variantForm: [
      { required: true, message: "变体形式不能为空", trigger: "blur" }
    ],
    standardForm: [
      { required: true, message: "还原标准形式不能为空", trigger: "blur" }
    ],
    kind: [
      { required: true, message: "种类不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询变体映射列表 */
const getList = async () => {
  loading.value = true;
  const res = await listVariantMap(queryParams.value);
  variantMapList.value = res.rows;
  total.value = res.total;
  loading.value = false;
}

/** 取消按钮 */
const cancel = () => {
  reset();
  dialog.visible = false;
}

/** 表单重置 */
const reset = () => {
  form.value = {...initFormData};
  variantMapFormRef.value?.resetFields();
}

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
}

/** 重置按钮操作 */
const resetQuery = () => {
  queryFormRef.value?.resetFields();
  handleQuery();
}

/** 多选框选中数据 */
const handleSelectionChange = (selection: VariantMapVO[]) => {
  ids.value = selection.map(item => item.mapId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加变体映射";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: VariantMapVO) => {
  reset();
  const _mapId = row?.mapId || ids.value[0]
  const res = await getVariantMap(_mapId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改变体映射";
}

/** 提交按钮 */
const submitForm = () => {
  variantMapFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.mapId) {
        await updateVariantMap(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addVariantMap(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: VariantMapVO) => {
  const _mapIds = row?.mapId || ids.value;
  await proxy?.$modal.confirm('是否确认删除变体映射编号为"' + _mapIds + '"的数据项？').finally(() => loading.value = false);
  await delVariantMap(_mapIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('business/variantMap/export', {
    ...queryParams.value
  }, `variantMap_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
});
</script>
