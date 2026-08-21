package com.scheduling.cli;

import com.scheduling.domain.Employee;
import com.scheduling.domain.LaborRules;
import com.scheduling.domain.Leave;
import com.scheduling.domain.ShiftSlot;

import java.util.List;

/**
 * 排班策略：把未指派的槽位分配到员工，返回指派后的槽位列表。
 *
 * <p>实现可互替（贪心 baseline、Timefold 求解等），供 CLI 编排与多策略对比复用。</p>
 */
public interface Strategy {

    List<ShiftSlot> solve(List<ShiftSlot> slots, List<Employee> employees,
                          List<Leave> leaves, LaborRules rules);
}
