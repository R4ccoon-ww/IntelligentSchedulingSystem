package com.scheduling.validator;

import com.scheduling.domain.Employee;
import com.scheduling.domain.LaborRules;
import com.scheduling.domain.Leave;
import com.scheduling.domain.ShiftSlot;

import java.util.ArrayList;
import java.util.List;

/**
 * 校验入口：对已求解的槽位列表独立重跑全部硬约束（H1–H5）与软约束（S1–S3），
 * 产出 {@link ValidationReport}（违规明细 + 打分分解）。
 *
 * <p>与 {@code com.scheduling.solver} 零依赖。</p>
 */
public class ValidatorService {

    private final HeadcountChecker headcountChecker = new HeadcountChecker();
    private final SkillChecker skillChecker = new SkillChecker();
    private final OverlapChecker overlapChecker = new OverlapChecker();
    private final LeaveChecker leaveChecker = new LeaveChecker();
    private final LaborRuleChecker laborRuleChecker = new LaborRuleChecker();
    private final PreferenceScorer preferenceScorer = new PreferenceScorer();
    private final FairnessScorer fairnessScorer = new FairnessScorer();

    public ValidationReport validate(List<ShiftSlot> slots, List<Employee> employees,
                                     List<Leave> leaves, LaborRules rules) {
        List<Violation> h1 = headcountChecker.check(slots);
        List<Violation> h2 = skillChecker.check(slots);
        List<Violation> h3 = overlapChecker.check(slots);
        List<Violation> h4 = leaveChecker.check(slots, leaves);
        List<Violation> h5 = laborRuleChecker.check(slots, rules);

        List<Violation> violations = new ArrayList<>();
        violations.addAll(h1);
        violations.addAll(h2);
        violations.addAll(h3);
        violations.addAll(h4);
        violations.addAll(h5);

        int s1 = preferenceScorer.s1(slots);
        int s2 = preferenceScorer.s2(slots, employees);
        int s3 = fairnessScorer.s3(slots);

        ScoreBreakdown breakdown = new ScoreBreakdown(
                h1.size(), h2.size(), h3.size(), h4.size(), h5.size(), s1, s2, s3);
        return new ValidationReport(violations, breakdown);
    }
}
