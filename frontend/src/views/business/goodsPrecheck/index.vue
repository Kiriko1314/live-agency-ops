<template>
  <div class="p-2 biz-page">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="预检结果" prop="result">
              <el-select v-model="queryParams.result" placeholder="请选择预检结果" clearable>
                <el-option v-for="o in bizOpt('precheckResult')" :key="String(o.value)" :label="o.label" :value="o.value" />
              </el-select>
            </el-form-item>
            <el-form-item label="不通过原因/禁排理由" prop="blocker">
              <el-input v-model="queryParams.blocker" placeholder="请输入不通过原因/禁排理由" clearable @keyup.enter="handleQuery" />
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:goodsPrecheck:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:goodsPrecheck:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:goodsPrecheck:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['business:goodsPrecheck:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="goodsPrecheckList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="预检记录ID" align="center" prop="precheckId" v-if="true" show-overflow-tooltip/>
        <el-table-column label="商单商品ID" align="center" prop="goodsId" show-overflow-tooltip/>
        <el-table-column label="预检结果" align="center" prop="result" show-overflow-tooltip :formatter="(_r, _c, v) => bizFmt('precheckResult', v)"/>
        <el-table-column label="不通过原因/禁排理由" align="center" prop="blocker" show-overflow-tooltip/>
        <el-table-column label="预检人" align="center" prop="checkerId" show-overflow-tooltip/>
        <el-table-column label="预检时间" align="center" prop="checkedAt" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.checkedAt, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" align="center" prop="createdAt" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.createdAt, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right"  class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:goodsPrecheck:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:goodsPrecheck:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改商品合规预检记录对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="goodsPrecheckFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="商单商品ID" prop="goodsId">
          <el-input v-model="form.goodsId" placeholder="请输入商单商品ID" />
        </el-form-item>
        <el-form-item label="预检结果" prop="result">
          <el-select v-model="form.result" placeholder="请选择预检结果" clearable>
            <el-option v-for="o in bizOpt('precheckResult')" :key="String(o.value)" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="不通过原因/禁排理由" prop="blocker">
          <el-input v-model="form.blocker" placeholder="请输入不通过原因/禁排理由" />
        </el-form-item>
        <el-form-item label="预检人" prop="checkerId">
          <el-input v-model="form.checkerId" placeholder="请输入预检人" />
        </el-form-item>
        <el-form-item label="预检时间" prop="checkedAt">
          <el-date-picker clearable
            v-model="form.checkedAt"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择预检时间">
          </el-date-picker>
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

<script setup name="GoodsPrecheck" lang="ts">
import { listGoodsPrecheck, getGoodsPrecheck, delGoodsPrecheck, addGoodsPrecheck, updateGoodsPrecheck } from '@/api/business/goodsPrecheck';
import { bizOpt, bizFmt } from '@/views/business/biz-ui';
import { GoodsPrecheckVO, GoodsPrecheckQuery, GoodsPrecheckForm } from '@/api/business/goodsPrecheck/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const goodsPrecheckList = ref<GoodsPrecheckVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const goodsPrecheckFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: GoodsPrecheckForm = {
  precheckId: undefined,
  goodsId: undefined,
  result: undefined,
  blocker: undefined,
  checkerId: undefined,
  checkedAt: undefined,
  createdAt: undefined,
  updatedAt: undefined,
  deleted: undefined
}
const data = reactive<PageData<GoodsPrecheckForm, GoodsPrecheckQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    goodsId: undefined,
    result: undefined,
    blocker: undefined,
    checkerId: undefined,
    checkedAt: undefined,
    createdAt: undefined,
    updatedAt: undefined,
    deleted: undefined,
    params: {
    }
  },
  rules: {
    precheckId: [
      { required: true, message: "预检记录ID不能为空", trigger: "blur" }
    ],
    goodsId: [
      { required: true, message: "商单商品ID不能为空", trigger: "blur" }
    ],
    result: [
      { required: true, message: "预检结果不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询商品合规预检记录列表 */
const getList = async () => {
  loading.value = true;
  const res = await listGoodsPrecheck(queryParams.value);
  goodsPrecheckList.value = res.rows;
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
  goodsPrecheckFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: GoodsPrecheckVO[]) => {
  ids.value = selection.map(item => item.precheckId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加商品合规预检记录";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: GoodsPrecheckVO) => {
  reset();
  const _precheckId = row?.precheckId || ids.value[0]
  const res = await getGoodsPrecheck(_precheckId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改商品合规预检记录";
}

/** 提交按钮 */
const submitForm = () => {
  goodsPrecheckFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.precheckId) {
        await updateGoodsPrecheck(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addGoodsPrecheck(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: GoodsPrecheckVO) => {
  const _precheckIds = row?.precheckId || ids.value;
  await proxy?.$modal.confirm('是否确认删除商品合规预检记录编号为"' + _precheckIds + '"的数据项？').finally(() => loading.value = false);
  await delGoodsPrecheck(_precheckIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('business/goodsPrecheck/export', {
    ...queryParams.value
  }, `goodsPrecheck_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
});
</script>
