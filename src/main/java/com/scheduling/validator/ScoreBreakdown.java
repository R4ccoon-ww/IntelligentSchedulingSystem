package com.scheduling.validator;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 打分分解：硬分（H1–H5 加权和）与软分（S1 + S2 − S3），以及逐约束计数/数值。
 *
 * <p>硬分 = H1×100 + H2×1000 + H3×100000 + H4×10000 + H5×10；
 * 软分 = S1 + S2 − S3。</p>
 */
public class ScoreBreakdown {

    private final int h1;
    private final int h2;
    private final int h3;
    private final int h4;
    private final int h5;
    private final int s1;
    private final int s2;
    private final int s3;

    public ScoreBreakdown(int h1, int h2, int h3, int h4, int h5, int s1, int s2, int s3) {
        this.h1 = h1;
        this.h2 = h2;
        this.h3 = h3;
        this.h4 = h4;
        this.h5 = h5;
        this.s1 = s1;
        this.s2 = s2;
        this.s3 = s3;
    }

    public int hardScore() {
        return h1 * HeadcountChecker.WEIGHT
                + h2 * SkillChecker.WEIGHT
                + h3 * OverlapChecker.WEIGHT
                + h4 * LeaveChecker.WEIGHT
                + h5 * LaborRuleChecker.WEIGHT;
    }

    public int softScore() {
        return s1 + s2 - s3;
    }

    /**
     * 逐约束计数/数值：硬约束为违规条数，软约束为命中/罚分数值。
     */
    public Map<String, Integer> perConstraint() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("H1", h1);
        map.put("H2", h2);
        map.put("H3", h3);
        map.put("H4", h4);
        map.put("H5", h5);
        map.put("S1", s1);
        map.put("S2", s2);
        map.put("S3", s3);
        return map;
    }

    public String toText() {
        return "硬分 = " + h1 + "×" + HeadcountChecker.WEIGHT
                + " + " + h2 + "×" + SkillChecker.WEIGHT
                + " + " + h3 + "×" + OverlapChecker.WEIGHT
                + " + " + h4 + "×" + LeaveChecker.WEIGHT
                + " + " + h5 + "×" + LaborRuleChecker.WEIGHT
                + " = " + hardScore()
                + "\n"
                + "软分 = " + s1 + " + " + s2 + " - " + s3 + " = " + softScore();
    }
}
