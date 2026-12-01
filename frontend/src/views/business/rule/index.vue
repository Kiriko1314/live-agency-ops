<template>
  <div class="p-2 biz-page">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="匹配模式/关键词" prop="pattern">
              <el-input v-model="queryParams.pattern" placeholder="请输入匹配模式/关键词" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="严重度" prop="severity">
              <el-select v-model="queryParams.severity" placeholder="请选择严重度" clearable>
                <el-option v-for="o in bizOpt('severity')" :key="String(o.value)" :label="o.label" :value="o.value" />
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:rule:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:rule:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:rule:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['business:rule:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="ruleList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="规则ID" align="center" prop="ruleId" v-if="true" show-overflow-tooltip/>
        <el-table-column label="规则包ID" align="center" prop="packId" show-overflow-tooltip/>
        <el-table-column label="匹配模式/关键词" align="center" prop="pattern" show-overflow-tooltip/>
        <el-table-column label="违规类型" align="center" prop="type" show-overflow-tooltip :formatter="(_r, _c, v) => bizFmt('ruleType', v)"/>
        <el-table-column label="严重度" align="center" prop="severity" show-overflow-tooltip :formatter="(_r, _c, v) => bizFmt('severity', v)"/>
        <el-table-column label="加权权重" align="center" prop="weight" show-overflow-tooltip/>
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
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:rule:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:rule:remove']"></el-button>
            </el-tooltip>
            <el-tooltip content="发布" placement="top">
              <el-button link type="success" icon="Upload" @click="handlePublish(scope.row)" v-hasPermi="['business:rule:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="停用" placement="top">
              <el-button link type="warning" icon="Download" @click="handleRetire(scope.row)" v-hasPermi="['business:rule:edit']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改规则对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="ruleFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="规则包ID" prop="packId">
          <el-input v-model="form.packId" placeholder="请输入规则包ID" />
        </el-form-item>
        <el-form-item label="匹配模式/关键词" prop="pattern">
          <el-input v-model="form.pattern" placeholder="请输入匹配模式/关键词" />
        </el-form-item>
        <el-form-item label="严重度" prop="severity">
          <el-select v-model="form.severity" placeholder="请选择严重度" clearable>
            <el-option v-for="o in bizOpt('severity')" :key="String(o.value)" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="加权权重" prop="weight">
          <el-input v-model="form.weight" placeholder="请输入加权权重" />
        </el-form-item>
        <el-form-item label="启用" prop="enabled">
          <el-select v-model="form.enabled" placeholder="请选择启用" clearable>
            <el-option v-for="o in bizOpt('enabled')" :key="String(o.value)" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
              <el-form-item label="违规类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择违规类型" clearable>
            <el-option v-for="o in bizOpt('ruleType')" :key="String(o.value)" :label="o.label" :value="o.value" />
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

<script setup name="Rule" lang="ts">
import { listRule, getRule, delRule, addRule, updateRule } from '@/api/business/rule';
import { bizOpt, bizFmt } from '@/views/business/biz-ui';
import request from '@/utils/request';
import { RuleVO, RuleQuery, RuleForm } from '@/api/business/rule/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const ruleList = ref<RuleVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const ruleFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: RuleForm = {
  ruleId: undefined,
  packId: undefined,
  pattern: undefined,
  type: undefined,
  severity: undefined,
  weight: undefined,
  enabled: undefined,
  createdAt: undefined,
  updatedAt: undefined,
  deleted: undefined
}
const data = reactive<PageData<RuleForm, RuleQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    packId: undefined,
    pattern: undefined,
    type: undefined,
    severity: undefined,
    weight: undefined,
    enabled: undefined,
    createdAt: undefined,
    updatedAt: undefined,
    deleted: undefined,
    params: {
    }
  },
  rules: {
    ruleId: [
      { required: true, message: "规则ID不能为空", trigger: "blur" }
    ],
    packId: [
      { required: true, message: "规则包ID不能为空", trigger: "blur" }
    ],
    pattern: [
      { required: true, message: "匹配模式/关键词不能为空", trigger: "blur" }
    ],
    type: [
      { required: true, message: "违规类型不能为空", trigger: "change" }
    ],
    severity: [
      { required: true, message: "严重度不能为空", trigger: "blur" }
    ],
    weight: [
      { required: true, message: "加权权重不能为空", trigger: "blur" }
    ],
    enabled: [
      { required: true, message: "启用不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询规则列表 */
const getList = async () => {
  loading.value = true;
  const res = await listRule(queryParams.value);
  ruleList.value = res.rows;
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
  ruleFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: RuleVO[]) => {
  ids.value = selection.map(item => item.ruleId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加规则";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: RuleVO) => {
  reset();
  const _ruleId = row?.ruleId || ids.value[0]
  const res = await getRule(_ruleId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改规则";
}

/** 提交按钮 */
const submitForm = () => {
  ruleFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.ruleId) {
        await updateRule(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addRule(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: RuleVO) => {
  const _ruleIds = row?.ruleId || ids.value;
  await proxy?.$modal.confirm('是否确认删除规则编号为"' + _ruleIds + '"的数据项？').finally(() => loading.value = false);
  await delRule(_ruleIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('business/rule/export', {
    ...queryParams.value
  }, `rule_${new Date().getTime()}.xlsx`)
}

const pubText = (v: any) => (v === 'published' ? '已发布' : v === 'retired' ? '已停用' : '草稿');
async function handlePublish(row: RuleVO) {
  await request({ url: '/business/rule/publish/' + row.ruleId, method: 'post' });
  proxy?.$modal.msgSuccess('已发布');
  await getList();
}
async function handleRetire(row: RuleVO) {
  await proxy?.$modal.confirm('确认停用该规则？停用后不再参与预检。');
  await request({ url: '/business/rule/retire/' + row.ruleId, method: 'post' });
  proxy?.$modal.msgSuccess('已停用');
  await getList();
}

onMounted(() => {
  getList();
});
</script>
