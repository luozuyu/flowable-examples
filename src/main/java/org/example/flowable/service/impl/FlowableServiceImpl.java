package org.example.flowable.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.example.flowable.dto.TaskQueryDTO;
import org.example.flowable.service.WorkFlowService;
import org.example.flowable.vo.*;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.bpmn.model.FlowNode;
import org.flowable.bpmn.model.SequenceFlow;
import org.flowable.common.engine.impl.identity.Authentication;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.history.HistoricProcessInstanceQuery;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.image.impl.DefaultProcessDiagramGenerator;
import org.flowable.task.api.Task;
import org.flowable.task.api.TaskQuery;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.flowable.task.api.history.HistoricTaskInstanceQuery;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Flowable 工作流服务接口
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FlowableServiceImpl implements WorkFlowService {
    private final RepositoryService repositoryService;
    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final HistoryService historyService;


    @Override // 我的申请：基于 HistoricProcessInstanceQuery
    public PageVO<ApplyTaskVO> getMyAppliedTasks(TaskQueryDTO dto) {
        HistoricProcessInstanceQuery query = historyService.createHistoricProcessInstanceQuery()
                .startedBy(dto.getUserId())
                .orderByProcessInstanceStartTime().desc();

        // 分页搜索
        if (StringUtils.hasText(dto.getProcName())) query.processDefinitionName(dto.getProcName());
        if (StringUtils.hasText(dto.getApplyItem())) query.processInstanceNameLike("%" + dto.getApplyItem() + "%");
        if (dto.getStartTime() != null) query.startedAfter(dto.getStartTime());
        if (dto.getEndTime() != null) query.startedBefore(dto.getEndTime());
        List<HistoricProcessInstance> list = query.listPage((dto.getPage() - 1) * dto.getSize(), dto.getSize());
        List<ApplyTaskVO> voList = list.stream().map(inst -> {
            ApplyTaskVO vo = new ApplyTaskVO();
            vo.setProcessInstanceId(inst.getId());
            vo.setProcessName(inst.getProcessDefinitionName());
            vo.setBusinessKey(inst.getBusinessKey());
            vo.setApplyItem(inst.getName());
            vo.setStartTime(inst.getStartTime());
            vo.setEndTime(inst.getEndTime());
            vo.setDuration(inst.getDurationInMillis());
            vo.setStatus(inst.getEndTime() == null ? "进行中" : "已结束");
            // 获取当前节点 (如果没结束)
            if (inst.getEndTime() == null) {
                List<Task> tasks = taskService.createTaskQuery().processInstanceId(inst.getId()).list();
                vo.setCurrNode(tasks.stream()
                        .map(t -> "%s(%s)".formatted(t.getName(), t.getAssignee() != null ? t.getAssignee() : "未签收"))
                        .collect(Collectors.joining(" | ")));
            } else {
                vo.setCurrNode("流程已结束");
            }
            return vo;
        }).toList();
        return PageVO.of(voList, query.count());
    }

    @Override // 我的待办：基于 TaskQuery
    public PageVO<TodoTaskVO> getMyPendingTasks(TaskQueryDTO dto) {
        TaskQuery query = taskService.createTaskQuery()
                .taskCandidateOrAssigned(dto.getUserId())
                .taskCandidateGroupIn(dto.getGroupIds())
                .orderByTaskCreateTime().desc();

        // 分页搜索
        if (StringUtils.hasText(dto.getProcName())) query.processDefinitionNameLike("%" + dto.getProcName() + "%");
        if (dto.getStartTime() != null) query.taskCreatedAfter(dto.getStartTime());
        if (dto.getEndTime() != null) query.taskCreatedBefore(dto.getEndTime());

        if (StringUtils.hasText(dto.getApplyItem())) { // 根据流程实例名称进行过滤
            List<String> procInstIds = historyService.createHistoricProcessInstanceQuery()
                    .processInstanceNameLike("%" + dto.getApplyItem() + "%")
                    .list()
                    .stream()
                    .map(HistoricProcessInstance::getId)
                    .toList();
            if (procInstIds.isEmpty()) {
                return PageVO.of(null, 0);
            }
            query.processInstanceIdIn(procInstIds);
        }
        List<Task> list = query.listPage((dto.getPage() - 1) * dto.getSize(), dto.getSize());
        List<TodoTaskVO> voList = list.stream().map(task -> {
            // 获取流程实例信息
            HistoricProcessInstance inst = historyService.createHistoricProcessInstanceQuery()
                    .processInstanceId(task.getProcessInstanceId()).singleResult();
            TodoTaskVO vo = new TodoTaskVO();
            vo.setProcessInstanceId(inst.getId());
            vo.setProcessName(inst.getProcessDefinitionName());
            vo.setApplyItem(inst.getName());
            vo.setBusinessKey(inst.getBusinessKey());
            vo.setApply(inst.getStartUserId());
            vo.setAssignee(task.getAssignee() != null ? task.getAssignee() : "未签收");
            vo.setTaskId(task.getId());
            vo.setCurrTask(task.getName());
            vo.setCreateTime(task.getCreateTime());
            return vo;
        }).toList();
        return PageVO.of(voList, query.count());
    }

    @Override // 我的已办：基于 HistoricTaskInstanceQuery
    public PageVO<DoneTaskVO> getMyCompletedTasks(TaskQueryDTO dto) {
        HistoricTaskInstanceQuery query = historyService.createHistoricTaskInstanceQuery()
                .taskAssignee(dto.getUserId())
                .finished()
                .orderByHistoricTaskInstanceEndTime().desc();

        // 分页搜索
        if (StringUtils.hasText(dto.getProcName())) query.processDefinitionNameLike("%" + dto.getProcName() + "%");
        if (dto.getStartTime() != null) query.taskCompletedAfter(dto.getStartTime());
        if (dto.getEndTime() != null) query.taskCompletedBefore(dto.getEndTime());
        if (StringUtils.hasText(dto.getApplyItem())) {
            List<String> procInstIds = historyService.createHistoricProcessInstanceQuery()
                    .processInstanceNameLike("%" + dto.getApplyItem() + "%")
                    .list()
                    .stream()
                    .map(HistoricProcessInstance::getId)
                    .toList();
            if (procInstIds.isEmpty()) {
                return PageVO.of(null, 0);
            }
            query.processInstanceIdIn(procInstIds);
        }
        List<HistoricTaskInstance> list = query.listPage((dto.getPage() - 1) * dto.getSize(), dto.getSize());
        long total = query.count();

        List<DoneTaskVO> voList = list.stream().map(hTask -> {
            // 获取流程实例信息
            HistoricProcessInstance inst = historyService.createHistoricProcessInstanceQuery()
                    .processInstanceId(hTask.getProcessInstanceId()).singleResult();
            DoneTaskVO vo = new DoneTaskVO();
            vo.setProcessInstanceId(inst.getId());
            vo.setProcessName(inst.getProcessDefinitionName());
            vo.setApplyItem(inst.getName());
            vo.setBusinessKey(inst.getBusinessKey());
            vo.setTaskNode(hTask.getName());
            vo.setStartTime(hTask.getCreateTime());
            vo.setEndTime(hTask.getEndTime());
            // 当前流程进度
            if (inst.getEndTime() == null) {
                List<Task> tasks = taskService.createTaskQuery().processInstanceId(inst.getId()).list();
                vo.setCurrNode(tasks.stream().map(Task::getName).collect(Collectors.joining(",")));
                vo.setStatus("处理中");
            } else {
                vo.setCurrNode("已归档");
                vo.setStatus("已完成");
            }
            return vo;
        }).toList();
        return PageVO.of(voList, total);
    }

    @Override // 审批流程：基于 HistoricTaskInstanceQuery
    public List<ApproveProcessVO> getApprovalRecords(String procInstId) {
        return historyService.createHistoricTaskInstanceQuery()
                .processInstanceId(procInstId)
                .orderByHistoricTaskInstanceEndTime().desc()
                .list().stream().map(hTask -> {
                    ApproveProcessVO vo = new ApproveProcessVO();
                    vo.setCurrTask(hTask.getName());
                    vo.setAssignee(hTask.getAssignee() != null ? hTask.getAssignee() : "未签收");
                    vo.setCreateTime(hTask.getCreateTime());
                    vo.setEndTime(hTask.getEndTime());
                    return vo;
                }).toList();
    }

    @Override
    public byte[] getProcessDiagram(String procInstId) {
        // 1. 获取流程实例历史
        HistoricProcessInstance instance = historyService.createHistoricProcessInstanceQuery()
                .processInstanceId(procInstId).singleResult();
        if (instance == null) return new byte[0];

        // 2. 获取 BPMN 模型
        BpmnModel bpmnModel = repositoryService.getBpmnModel(instance.getProcessDefinitionId());

        // 3. 获取所有历史活动实例（按开始时间排序）
        List<HistoricActivityInstance> historyActivities = historyService.createHistoricActivityInstanceQuery()
                .processInstanceId(procInstId)
                .orderByHistoricActivityInstanceStartTime().asc()
                .list();

        // 4. 提取已执行的节点 ID
        List<String> highLightedActivities = historyActivities.stream()
                .map(HistoricActivityInstance::getActivityId)
                .toList();

        // 5. 提取已执行的连线 ID
        List<String> highLightedFlows = getHighLightedFlows(bpmnModel, historyActivities);

        // 6. 生成图片流
        DefaultProcessDiagramGenerator generator = new DefaultProcessDiagramGenerator();
        try (InputStream inputStream = generator.generateDiagram(bpmnModel, "png",
                highLightedActivities, highLightedFlows,
                "宋体", "宋体", "宋体",
                null, 1.0, true)) {
            return IOUtils.toByteArray(inputStream);
        } catch (IOException e) {
            log.error("生成流程图失败, procInstId: {}", procInstId, e);
            return new byte[0];
        }
    }

    /**
     * 获取需要高亮的连线 ID
     */
    private List<String> getHighLightedFlows(BpmnModel bpmnModel, List<HistoricActivityInstance> historyActivities) {
        // 1. 最优解：直接从历史活动中过滤出类型为 sequenceFlow 的记录
        List<String> highLightedFlows = historyActivities.stream()
                .filter(instance -> "sequenceFlow".equals(instance.getActivityType()))
                .map(HistoricActivityInstance::getActivityId)
                .collect(Collectors.toList());
        // 如果配置了记录连线历史，直接返回即可
        if (!highLightedFlows.isEmpty()) return highLightedFlows;

        // 2. 降级方案：推导连线法 (未开启连线历史记录时生效)
        for (HistoricActivityInstance curr : historyActivities) {
            FlowElement flowElement = bpmnModel.getMainProcess().getFlowElement(curr.getActivityId(), true);
            if (!(flowElement instanceof FlowNode flowNode)) continue;
            for (SequenceFlow sequenceFlow : flowNode.getOutgoingFlows()) {
                String targetRef = sequenceFlow.getTargetRef();
                // 核心推导逻辑：目标节点在历史中存在，且开始时间 >= 当前节点的结束时间
                boolean isRealPath = historyActivities.stream().anyMatch(inst ->
                        inst.getActivityId().equals(targetRef) && (curr.getEndTime() == null || !inst.getStartTime().before(curr.getEndTime()))
                );
                if (isRealPath) highLightedFlows.add(sequenceFlow.getId());
            }
        }
        return highLightedFlows;
    }

    @Override
    public String startProcess(String userId, String procDefKey, String bizKey, Map<String, Object> variables, String applyItem) {
        Authentication.setAuthenticatedUserId(userId); // 设置流程启动人
        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey(procDefKey, bizKey, variables);
        runtimeService.setProcessInstanceName(processInstance.getId(), applyItem);
        log.info("启动流程：instanceId:{}, variables:{}", processInstance.getId(), variables);
        return processInstance.getId();
    }

    @Override
    public void terminateProcess(String procInstId, String reason) {
        runtimeService.deleteProcessInstance(procInstId, reason);
    }

    @Override
    public void approveTask(String taskId, Map<String, Object> variables) {
        /*Task task = taskService.createTaskQuery().taskId(taskId)
                .taskCandidateOrAssigned(userId)
                .taskCandidateGroupIn(groupIds)
                .singleResult();
        if (task == null) throw new RuntimeException("无权审批或任务不存在");*/
        taskService.complete(taskId, variables);
        log.info("审批任务：taskId:{}, variables:{}", taskId, variables);
    }

    @Override
    public void claimTask(String taskId, String userId) {
        if (userId != null) {
            Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
            if (task != null && task.getAssignee() == null) taskService.claim(taskId, userId);
        } else {
            taskService.unclaim(taskId);
        }
    }

    @Override
    public void transferTask(String taskId, String userId) {
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        if (task != null) taskService.setAssignee(taskId, userId);
    }
}
