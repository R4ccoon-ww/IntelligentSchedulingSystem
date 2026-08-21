package com.scheduling.validator;

import java.util.List;

/**
 * 校验结果：违规明细列表 + 打分分解。
 *
 * @param violations 硬约束违规明细（H1–H5）
 * @param breakdown  打分分解（硬分/软分及逐约束数值）
 */
public record ValidationReport(List<Violation> violations, ScoreBreakdown breakdown) {
}
