<template>
  <div class="p-2 biz-page">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="分值变化" prop="delta">
              <el-input v-model="queryParams.delta" placeholder="请输入分值变化" clearable @keyup.enter="handleQuery" />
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:scoreDetail:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:scoreDetail:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:scoreDetail:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['business:scoreDetail:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <div class="lens-bar">当前视角：<b>{{ lensLabel }}</b><span v-if="lens === 'compliance'"> · 关注违规/整改/标注来源与合规扣分</span><span v-else> · 关注经营事件与分值影响</span></div>
      <el-table v-loading="loading" border :data="scoreDetailList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="明细ID" align="center" prop="detailId" v-if="true" show-overflow-tooltip/>
        <el-table-column label="主播ID" align="center" prop="anchorId" show-overflow-tooltip/>
        <el-table-column label="事件类型" align="center" prop="eventType" show-overflow-tooltip :formatter="(_r, _c, v) => bizFmt('eventType', v)"/>
        <el-table-column :label="lens === 'compliance' ? '合规分值变化' : '经营分值变化'" align="center" prop="delta" show-overflow-tooltip/>
        <el-table-column v-if="lens === 'compliance'" label="来源ID(违规项/整改/标注ID)" align="center" prop="sourceId" show-overflow-tooltip/>
        <el-table-column label="发生时间" align="center" prop="createdAt" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.createdAt, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right"  class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:scoreDetail:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:scoreDetail:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改画像评分明细对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="scoreDetailFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="主播ID" prop="anchorId">
          <el-input v-model="form.anchorId" placeholder="请输入主播ID" />
        </el-form-item>
        <el-form-item label="分值变化" prop="delta">
          <el-input v-model="form.delta" placeholder="请输入分值变化" />
        </el-form-item>
        <el-form-item label="来源ID(违规项/整改/标注ID)" prop="sourceId">
          <el-input v-model="form.sourceId" placeholder="请输入来源ID(违规项/整改/标注ID)" />
        </el-form-item>
        <el-form-item label="发生时间" prop="createdAt">
          <el-date-picker clearable
            v-model="form.createdAt"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择发生时间">
          </el-date-picker>
        </el-form-item>
              <el-form-item label="事件类型" prop="eventType">
          <el-select v-model="form.eventType" placeholder="请选择事件类型" clearable>
            <el-option v-for="o in bizOpt('eventType')" :key="String(o.value)" :label="o.label" :value="o.value" />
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

<script setup name="ScoreDetail" lang="ts">
import { listScoreDetail, getScoreDetail, delScoreDetail, addScoreDetail, updateScoreDetail } from '@/api/business/scoreDetail';
import { bizOpt, bizFmt } from '@/views/business/biz-ui';
import { useUserStore } from '@/store/modules/user';
import { ScoreDetailVO, ScoreDetailQuery, ScoreDetailForm } from '@/api/business/scoreDetail/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const userStore = useUserStore();
// 角色自适应 lens：经理=经营扣分视角，复核员=合规扣分视角（同一页不同列/口径）
const lens = computed<'biz' | 'compliance'>(() => (userStore.roles.includes('rechecker') ? 'compliance' : 'biz'));
const lensLabel = computed(() => (lens.value === 'compliance' ? '合规扣分视角' : '经营扣分视角'));

const scoreDetailList = ref<ScoreDetailVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const scoreDetailFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: ScoreDetailForm = {
  detailId: undefined,
  anchorId: undefined,
  eventType: undefined,
  delta: undefined,
  sourceId: undefined,
  createdAt: undefined
}
const data = reactive<PageData<ScoreDetailForm, ScoreDetailQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    anchorId: undefined,
    eventType: undefined,
    delta: undefined,
    sourceId: undefined,
    createdAt: undefined,
    params: {
    }
  },
  rules: {
    detailId: [
      { required: true, message: "明细ID不能为空", trigger: "blur" }
    ],
    anchorId: [
      { required: true, message: "主播ID不能为空", trigger: "blur" }
    ],
    eventType: [
      { required: true, message: "事件类型不能为空", trigger: "change" }
    ],
    delta: [
      { required: true, message: "分值变化不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询画像评分明细列表 */
const getList = async () => {
  loading.value = true;
  const res = await listScoreDetail(queryParams.value);
  scoreDetailList.value = res.rows;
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
  scoreDetailFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: ScoreDetailVO[]) => {
  ids.value = selection.map(item => item.detailId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加画像评分明细";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: ScoreDetailVO) => {
  reset();
  const _detailId = row?.detailId || ids.value[0]
  const res = await getScoreDetail(_detailId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改画像评分明细";
}

/** 提交按钮 */
const submitForm = () => {
  scoreDetailFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.detailId) {
        await updateScoreDetail(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addScoreDetail(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: ScoreDetailVO) => {
  const _detailIds = row?.detailId || ids.value;
  await proxy?.$modal.confirm('是否确认删除画像评分明细编号为"' + _detailIds + '"的数据项？').finally(() => loading.value = false);
  await delScoreDetail(_detailIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('business/scoreDetail/export', {
    ...queryParams.value
  }, `scoreDetail_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
});
</script>

<style scoped>
.lens-bar {
  margin: 0 0 10px;
  padding: 6px 12px;
  border-radius: 6px;
  background: var(--el-fill-color-light);
  color: var(--el-text-color-secondary);
  font-size: 13px;
}
.lens-bar b {
  color: var(--el-color-primary);
}
</style>
