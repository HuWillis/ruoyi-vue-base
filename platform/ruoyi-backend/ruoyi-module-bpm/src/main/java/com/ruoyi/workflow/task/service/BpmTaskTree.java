package com.ruoyi.workflow.task.service;

import org.flowable.task.api.TaskInfo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 单个流程实例的加签关系。对运行任务和历史任务采用相同的子任务顺序。
 *
 * @param <T> Flowable 运行任务或历史任务
 * @author HuWillis
 * @since 1.0.0
 */
public final class BpmTaskTree<T extends TaskInfo> {

    /**
     * 按父任务编号分组，同级保留查询顺序。
     *
     * @since 1.0.0
     */
    private final Map<String, List<T>> children = new HashMap<>();

    /**
     * 一次建立索引，供同一次审批详情中的多个节点复用。
     *
     * @param tasks 已限定租户和流程实例的任务
     * @since 1.0.0
     */
    public BpmTaskTree(List<T> tasks) {
        if (tasks == null) {
            return;
        }
        for (T task : tasks) {
            String parent = task.getParentTaskId();
            if (parent != null && !parent.isEmpty()) {
                children.computeIfAbsent(parent, key -> new ArrayList<>()).add(task);
            }
        }
    }

    /**
     * 保留原先同级先入列、末级分支先展开的顺序。遇到历史环路时跳过已访问编号。
     *
     * @param parentId 父任务编号
     * @return 不含父任务的所有后代，每个任务只出现一次
     * @since 1.0.0
     */
    public List<T> descendantsOf(String parentId) {
        List<T> result = new ArrayList<>();
        if (!children.containsKey(parentId)) {
            return result;
        }
        Deque<String> pending = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        pending.push(parentId);
        visited.add(parentId);
        while (!pending.isEmpty()) {
            for (T child : children.get(pending.pop())) {
                String id = child.getId();
                if (visited.add(id)) {
                    result.add(child);
                    if (children.containsKey(id)) {
                        pending.push(id);
                    }
                }
            }
        }
        return result;
    }
}
