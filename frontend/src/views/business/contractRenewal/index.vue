<template>
  <div class="p-2 biz-page">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="变更前比例(%)" prop="beforeRate">
              <el-input v-model="queryParams.beforeRate" placeholder="请输入变更前比例(%)" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="变更后比例(%)" prop="afterRate">
              <el-input v-model="queryParams.afterRate" placeholder="请输入变更后比例(%)" clearable @keyup.enter="handleQuery" />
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:contractRenewal:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:contractRenewal:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:contractRenewal:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['business:contractRenewal:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="contractRenewalList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="变更记录ID" align="center" prop="renewalId" v-if="true" show-overflow-tooltip/>
        <el-table-column label="合同ID" align="center" prop="contractId" show-overflow-tooltip/>
        <el-table-column label="变更类型" align="center" prop="changeType" show-overflow-tooltip :formatter="(_r, _c, v) => bizFmt('changeType', v)"/>
        <el-table-column label="变更前比例(%)" align="center" prop="beforeRate" show-overflow-tooltip/>
        <el-table-column label="变更后比例(%)" align="center" prop="afterRate" show-overflow-tooltip/>
        <el-table-column label="续约后新到期日" align="center" prop="newEndDate" width="120">
          <template #default="scope">
            <span>{{ scope.row.newEndDate ? parseTime(scope.row.newEndDate, '{y}-{m}-{d}') : '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="生效日期" align="center" prop="effectiveDate" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.effectiveDate, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作人" align="center" prop="operatorId" show-overflow-tooltip/>
        <el-table-column label="备注" align="center" prop="remark" show-overflow-tooltip/>
        <el-table-column label="创建时间" align="center" prop="createdAt" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.createdAt, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right"  class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:contractRenewal:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:contractRenewal:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改合同变更/续约记录对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="contractRenewalFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="所属合同" prop="contractId">
          <el-select v-model="form.contractId" filterable style="width: 100%" placeholder="选择要变更/续约的合同">
            <el-option v-for="c in contracts" :key="c.contractId"
                       :label="`${c.contractNo}　${c.status || ''}　至 ${String(c.endDate || '').slice(0, 10)}`" :value="c.contractId" />
          </el-select>
        </el-form-item>
        <el-form-item label="变更前比例(%)" prop="beforeRate">
          <el-input v-model="form.beforeRate" placeholder="请输入变更前比例(%)" />
        </el-form-item>
        <el-form-item label="变更后比例(%)" prop="afterRate">
          <el-input v-model="form.afterRate" placeholder="请输入变更后比例(%)" />
        </el-form-item>
        <el-form-item label="续约后新到期日" prop="newEndDate">
          <el-date-picker v-model="form.newEndDate" type="date" value-format="YYYY-MM-DD HH:mm:ss"
                          placeholder="变更类型选「续约」时必填" style="width: 100%" />
          <div class="mut tip-sub">续约必须给新到期日：登记成功后系统会把它写回合同的到期日，合同到期预警随之消解。</div>
        </el-form-item>
        <el-form-item label="生效日期" prop="effectiveDate">
          <el-date-picker clearable
            v-model="form.effectiveDate"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择生效日期">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入备注" />
        </el-form-item>
              <el-form-item label="变更类型" prop="changeType">
          <el-select v-model="form.changeType" placeholder="请选择变更类型" clearable>
            <el-option v-for="o in bizOpt('changeType')" :key="String(o.value)" :label="o.label" :value="o.value" />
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

<script setup name="ContractRenewal" lang="ts">
import { listContractRenewal, getContractRenewal, delContractRenewal, addContractRenewal, updateContractRenewal } from '@/api/business/contractRenewal';
import { bizOpt, bizFmt } from '@/views/business/biz-ui';
import request from '@/utils/request';
import { ContractRenewalVO, ContractRenewalQuery, ContractRenewalForm } from '@/api/business/contractRenewal/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const contractRenewalList = ref<ContractRenewalVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const contractRenewalFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: ContractRenewalForm = {
  renewalId: undefined,
  contractId: undefined,
  changeType: undefined,
  beforeRate: undefined,
  afterRate: undefined,
  effectiveDate: undefined,
  operatorId: undefined,
  remark: undefined,
  createdAt: undefined,
  updatedAt: undefined,
  deleted: undefined
}
const data = reactive<PageData<ContractRenewalForm, ContractRenewalQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    contractId: undefined,
    changeType: undefined,
    beforeRate: undefined,
    afterRate: undefined,
    effectiveDate: undefined,
    operatorId: undefined,
    createdAt: undefined,
    updatedAt: undefined,
    deleted: undefined,
    params: {
    }
  },
  rules: {
    renewalId: [
      { required: true, message: "变更记录ID不能为空", trigger: "blur" }
    ],
    contractId: [
      { required: true, message: "合同ID不能为空", trigger: "blur" }
    ],
    changeType: [
      { required: true, message: "变更类型不能为空", trigger: "change" }
    ],
    effectiveDate: [
      { required: true, message: "生效日期不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 合同下拉：登记变更/续约要选具体合同，让经理输 contractId 等于逼他背主键（2026-11-26 自检） */
const contracts = ref<any[]>([]);
async function loadContracts() {
  try {
    const res: any = await request({ url: '/business/contract/list', method: 'get', params: { pageNum: 1, pageSize: 999 } });
    contracts.value = res.rows || [];
  } catch { contracts.value = []; }
}
onMounted(loadContracts);

/** 与后端 ContractRenewalServiceImpl 的口径一一对应，先在前端拦一道，免得填完一圈才吃报错 */
function checkRenewalSemantics() {
  const type = String(form.value.changeType || '').trim();
  if (!form.value.contractId) return '请选择所属合同';
  if (type === '续约' && !form.value.newEndDate) return '续约必须填写续约后新到期日，否则合同到期日无法回写';
  if (type === '变更' && (form.value.afterRate === undefined || form.value.afterRate === null || form.value.afterRate === '')) return '合同变更需填写变更后佣金比例';
  if (!type) return '请选择变更类型（续约/变更/终止）';
  return '';
}

/** 查询合同变更/续约记录列表 */
const getList = async () => {
  loading.value = true;
  const res = await listContractRenewal(queryParams.value);
  contractRenewalList.value = res.rows;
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
  // 生效日期是库表必填项，而这张表的口径就是「登记即生效」，默认给今天；
  // 不默认的话经理点确定会被表单校验静默拦下，连提示都没有（2026-11-26 实测踩到）
  const now = new Date();
  const pad = (n: number) => String(n).padStart(2, '0');
  form.value.effectiveDate = `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}:00`;
  contractRenewalFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: ContractRenewalVO[]) => {
  ids.value = selection.map(item => item.renewalId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加合同变更/续约记录";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: ContractRenewalVO) => {
  reset();
  const _renewalId = row?.renewalId || ids.value[0]
  const res = await getContractRenewal(_renewalId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改合同变更/续约记录";
}

/** 提交按钮 */
const submitForm = () => {
  contractRenewalFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      const bizErr = checkRenewalSemantics();
      if (bizErr) { proxy?.$modal.msgWarning(bizErr); return; }
      buttonLoading.value = true;
      if (form.value.renewalId) {
        await updateContractRenewal(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addContractRenewal(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: ContractRenewalVO) => {
  const _renewalIds = row?.renewalId || ids.value;
  await proxy?.$modal.confirm('是否确认删除合同变更/续约记录编号为"' + _renewalIds + '"的数据项？').finally(() => loading.value = false);
  await delContractRenewal(_renewalIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('business/contractRenewal/export', {
    ...queryParams.value
  }, `contractRenewal_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
});
</script>
