<template>
  <div class="p-2 biz-page">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="规则包名称" prop="packName">
              <el-input v-model="queryParams.packName" placeholder="请输入规则包名称" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="启用" prop="enabled">
              <el-select v-model="queryParams.enabled" placeholder="请选择启用" clearable>
                <el-option v-for="o in bizOpt('enabled')" :key="String(o.value)" :label="o.label" :value="o.value" />
              </el-select>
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:rulePack:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:rulePack:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:rulePack:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['business:rulePack:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="rulePackList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="规则包ID" align="center" prop="packId" v-if="true" show-overflow-tooltip/>
        <el-table-column label="规则包名称" align="center" prop="packName" show-overflow-tooltip/>
        <el-table-column label="适用类型" align="center" prop="contentType" show-overflow-tooltip :formatter="(_r, _c, v) => bizFmt('contentType', v)"/>
        <el-table-column label="启用" align="center" prop="enabled" show-overflow-tooltip :formatter="(_r, _c, v) => bizFmt('enabled', v)"/>
        <el-table-column label="发布状态" align="center" prop="pubStatus" show-overflow-tooltip :formatter="(_r, _c, v) => pubText(v)"/>
        <el-table-column label="创建时间" align="center" prop="createdAt" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.createdAt, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right"  class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:rulePack:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:rulePack:remove']"></el-button>
            </el-tooltip>
            <el-tooltip content="发布" placement="top">
              <el-button link type="success" icon="Upload" @click="handlePublish(scope.row)" v-hasPermi="['business:rulePack:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="停用" placement="top">
              <el-button link type="warning" icon="Download" @click="handleRetire(scope.row)" v-hasPermi="['business:rulePack:edit']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改规则包对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="rulePackFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="规则包名称" prop="packName">
          <el-input v-model="form.packName" placeholder="请输入规则包名称" />
        </el-form-item>
        <el-form-item label="启用" prop="enabled">
          <el-select v-model="form.enabled" placeholder="请选择启用" clearable>
            <el-option v-for="o in bizOpt('enabled')" :key="String(o.value)" :label="o.label" :value="o.value" />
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

<script setup name="RulePack" lang="ts">
import { listRulePack, getRulePack, delRulePack, addRulePack, updateRulePack } from '@/api/business/rulePack';
import { bizOpt, bizFmt } from '@/views/business/biz-ui';
import request from '@/utils/request';
import { RulePackVO, RulePackQuery, RulePackForm } from '@/api/business/rulePack/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const rulePackList = ref<RulePackVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const rulePackFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: RulePackForm = {
  packId: undefined,
  packName: undefined,
  contentType: undefined,
  enabled: undefined,
  createdAt: undefined,
  updatedAt: undefined,
  deleted: undefined
}
const data = reactive<PageData<RulePackForm, RulePackQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    packName: undefined,
    contentType: undefined,
    enabled: undefined,
    createdAt: undefined,
    updatedAt: undefined,
    deleted: undefined,
    params: {
    }
  },
  rules: {
    packId: [
      { required: true, message: "规则包ID不能为空", trigger: "blur" }
    ],
    packName: [
      { required: true, message: "规则包名称不能为空", trigger: "blur" }
    ],
    enabled: [
      { required: true, message: "启用不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询规则包列表 */
const getList = async () => {
  loading.value = true;
  const res = await listRulePack(queryParams.value);
  rulePackList.value = res.rows;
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
  rulePackFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: RulePackVO[]) => {
  ids.value = selection.map(item => item.packId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加规则包";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: RulePackVO) => {
  reset();
  const _packId = row?.packId || ids.value[0]
  const res = await getRulePack(_packId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改规则包";
}

/** 提交按钮 */
const submitForm = () => {
  rulePackFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.packId) {
        await updateRulePack(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addRulePack(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: RulePackVO) => {
  const _packIds = row?.packId || ids.value;
  await proxy?.$modal.confirm('是否确认删除规则包编号为"' + _packIds + '"的数据项？').finally(() => loading.value = false);
  await delRulePack(_packIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('business/rulePack/export', {
    ...queryParams.value
  }, `rulePack_${new Date().getTime()}.xlsx`)
}

const pubText = (v: any) => (v === 'published' ? '已发布' : v === 'retired' ? '已停用' : '草稿');
async function handlePublish(row: any) {
  await request({ url: '/business/rulePack/publish/' + row.packId, method: 'post' });
  proxy?.$modal.msgSuccess('已发布');
  await getList();
}
async function handleRetire(row: any) {
  await proxy?.$modal.confirm('确认停用该规则包？停用后其规则不再参与预检。');
  await request({ url: '/business/rulePack/retire/' + row.packId, method: 'post' });
  proxy?.$modal.msgSuccess('已停用');
  await getList();
}

onMounted(() => {
  getList();
});
</script>
