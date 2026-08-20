package com.scheduling.io;

import com.scheduling.domain.Employee;
import com.scheduling.domain.LaborRules;
import com.scheduling.domain.Leave;
import com.scheduling.domain.Shift;
import com.scheduling.domain.TrafficEntry;

import java.util.List;

/**
 * 一次排班所需的全部输入数据。
 *
 * @param employees  员工列表
 * @param leaves     请假列表
 * @param shifts     班次列表
 * @param traffic    客流统计列表
 * @param laborRules 劳动规则
 */
public record InputData(
        List<Employee> employees,
        List<Leave> leaves,
        List<Shift> shifts,
        List<TrafficEntry> traffic,
        LaborRules laborRules) {
}
