export interface ReviewTraceVO {
  /**
   * 留痕ID
   */
  traceId: string | number;

  /**
   * 审查任务ID(→t_review_task)
   */
  taskId: string | number;

  /**
   * 链路步骤(规则预检/变体还原/相似检测/依据检索/加权定级)
   */
  step: string;

  /**
   * 输入摘要
   */
  inputDigest: string;

  /**
   * 输出摘要
   */
  outputDigest: string;

  /**
   * 耗时(毫秒)
   */
  elapsedMs: number;

  /**
   * 执行时间
   */
  createdAt: string;

}

export interface ReviewTraceForm extends BaseEntity {
  /**
   * 留痕ID
   */
  traceId?: string | number;

  /**
   * 审查任务ID(→t_review_task)
   */
  taskId?: string | number;

  /**
   * 链路步骤(规则预检/变体还原/相似检测/依据检索/加权定级)
   */
  step?: string;

  /**
   * 输入摘要
   */
  inputDigest?: string;

  /**
   * 输出摘要
   */
  outputDigest?: string;

  /**
   * 耗时(毫秒)
   */
  elapsedMs?: number;

  /**
   * 执行时间
   */
  createdAt?: string;

}

export interface ReviewTraceQuery extends PageQuery {

  /**
   * 审查任务ID(→t_review_task)
   */
  taskId?: string | number;

  /**
   * 链路步骤(规则预检/变体还原/相似检测/依据检索/加权定级)
   */
  step?: string;

  /**
   * 输入摘要
   */
  inputDigest?: string;

  /**
   * 输出摘要
   */
  outputDigest?: string;

  /**
   * 耗时(毫秒)
   */
  elapsedMs?: number;

  /**
   * 执行时间
   */
  createdAt?: string;

  /**
   * 日期范围参数
   */
  params?: any;
}
