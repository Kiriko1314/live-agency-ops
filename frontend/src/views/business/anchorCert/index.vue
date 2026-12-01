<template>
  <div class="p-2 biz-page">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="证照编号" prop="certNo">
              <el-input v-model="queryParams.certNo" placeholder="请输入证照编号" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="到期已提醒" prop="remindFlag">
              <el-select v-model="queryParams.remindFlag" placeholder="请选择到期已提醒" clearable>
                <el-option v-for="o in bizOpt('remindFlag')" :key="String(o.value)" :label="o.label" :value="o.value" />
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:anchorCert:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:anchorCert:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:anchorCert:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['business:anchorCert:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="anchorCertList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="证照ID" align="center" prop="certId" v-if="true" show-overflow-tooltip/>
        <el-table-column label="主播ID" align="center" prop="anchorId" show-overflow-tooltip/>
        <el-table-column label="证照类型" align="center" prop="certType" show-overflow-tooltip :formatter="(_r, _c, v) => bizFmt('certType', v)"/>
        <el-table-column label="证照编号" align="center" prop="certNo" show-overflow-tooltip/>
        <el-table-column label="签发日期" align="center" prop="issueDate" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.issueDate, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="到期日期" align="center" prop="expireDate" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.expireDate, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="到期已提醒" align="center" prop="remindFlag" show-overflow-tooltip :formatter="(_r, _c, v) => bizFmt('remindFlag', v)"/>
        <el-table-column label="创建时间" align="center" prop="createdAt" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.createdAt, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right"  class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:anchorCert:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:anchorCert:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改主播资质证照对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="anchorCertFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="主播ID" prop="anchorId">
          <el-input v-model="form.anchorId" placeholder="请输入主播ID" />
        </el-form-item>
        <el-form-item label="证照编号" prop="certNo">
          <el-input v-model="form.certNo" placeholder="请输入证照编号" />
        </el-form-item>
        <el-form-item label="签发日期" prop="issueDate">
          <el-date-picker clearable
            v-model="form.issueDate"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择签发日期">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="到期日期" prop="expireDate">
          <el-date-picker clearable
            v-model="form.expireDate"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择到期日期">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="到期已提醒" prop="remindFlag">
          <el-select v-model="form.remindFlag" placeholder="请选择到期已提醒" clearable>
            <el-option v-for="o in bizOpt('remindFlag')" :key="String(o.value)" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
              <el-form-item label="证照类型" prop="certType">
          <el-select v-model="form.certType" placeholder="请选择证照类型" clearable>
            <el-option v-for="o in bizOpt('certType')" :key="String(o.value)" :label="o.label" :value="o.value" />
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

<script setup name="AnchorCert" lang="ts">
import { listAnchorCert, getAnchorCert, delAnchorCert, addAnchorCert, updateAnchorCert } from '@/api/business/anchorCert';
import { bizOpt, bizFmt } from '@/views/business/biz-ui';
import { AnchorCertVO, AnchorCertQuery, AnchorCertForm } from '@/api/business/anchorCert/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const anchorCertList = ref<AnchorCertVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const anchorCertFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: AnchorCertForm = {
  certId: undefined,
  anchorId: undefined,
  certType: undefined,
  certNo: undefined,
  issueDate: undefined,
  expireDate: undefined,
  remindFlag: undefined,
  createdAt: undefined,
  updatedAt: undefined,
  deleted: undefined
}
const data = reactive<PageData<AnchorCertForm, AnchorCertQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    anchorId: undefined,
    certType: undefined,
    certNo: undefined,
    issueDate: undefined,
    expireDate: undefined,
    remindFlag: undefined,
    createdAt: undefined,
    updatedAt: undefined,
    deleted: undefined,
    params: {
    }
  },
  rules: {
    certId: [
      { required: true, message: "证照ID不能为空", trigger: "blur" }
    ],
    anchorId: [
      { required: true, message: "主播ID不能为空", trigger: "blur" }
    ],
    certType: [
      { required: true, message: "证照类型不能为空", trigger: "change" }
    ],
    remindFlag: [
      { required: true, message: "到期已提醒不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询主播资质证照列表 */
const getList = async () => {
  loading.value = true;
  const res = await listAnchorCert(queryParams.value);
  anchorCertList.value = res.rows;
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
  anchorCertFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: AnchorCertVO[]) => {
  ids.value = selection.map(item => item.certId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加主播资质证照";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: AnchorCertVO) => {
  reset();
  const _certId = row?.certId || ids.value[0]
  const res = await getAnchorCert(_certId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改主播资质证照";
}

/** 提交按钮 */
const submitForm = () => {
  anchorCertFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.certId) {
        await updateAnchorCert(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addAnchorCert(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: AnchorCertVO) => {
  const _certIds = row?.certId || ids.value;
  await proxy?.$modal.confirm('是否确认删除主播资质证照编号为"' + _certIds + '"的数据项？').finally(() => loading.value = false);
  await delAnchorCert(_certIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('business/anchorCert/export', {
    ...queryParams.value
  }, `anchorCert_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
});
</script>
