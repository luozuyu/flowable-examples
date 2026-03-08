package org.example.flowable.controller;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.example.flowable.dto.TaskQueryDTO;
import org.example.flowable.service.WorkFlowService;
import org.example.flowable.vo.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 工作流控制器
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/flowable")
public class FlowableController {
    private final WorkFlowService workFlowService;

    /**
     * 查询我的申请
     */
    @GetMapping("/apply")
    public PageVO<ApplyTaskVO> getMyAppliedTasks(TaskQueryDTO dto) {
        return workFlowService.getMyAppliedTasks(dto);
    }

    /**
     * 查询我的待办
     */
    @GetMapping("/todo")
    public PageVO<TodoTaskVO> getMyPendingTasks(TaskQueryDTO dto) {
        return workFlowService.getMyPendingTasks(dto);
    }

    /**
     * 查询我的已办
     */
    @GetMapping("/done")
    public PageVO<DoneTaskVO> getMyCompletedTasks(TaskQueryDTO dto) {
        return workFlowService.getMyCompletedTasks(dto);
    }

    /**
     * 查询审批记录
     */
    @GetMapping("/records")
    public List<ApproveProcessVO> getApprovalRecords(@RequestParam String procInstId) {
        return workFlowService.getApprovalRecords(procInstId);
    }

    /**
     * 获取流程图
     */
    @GetMapping("/diagram")
    public ResponseEntity<byte[]> getProcessDiagram(@RequestParam String procInstId) {
        byte[] diagram = workFlowService.getProcessDiagram(procInstId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_PNG);
        headers.setContentLength(diagram.length);
        return ResponseEntity.ok().headers(headers).body(diagram);
    }

    /**
     * 启动流程
     */
    @PostMapping("/start")
    public String startProcess(@RequestBody StartProcessRequest request) {
        return workFlowService.startProcess(
                request.getProcDefKey(),
                request.getUserId(),
                request.getBizKey(),
                request.getVariables(),
                request.getApplyItem()
        );
    }

    /**
     * 终止流程
     */
    @PostMapping("/stop")
    public void stopProcess(@RequestParam String procInstId, @RequestParam(required = false) String reason) {
        workFlowService.terminateProcess(procInstId, reason);
    }

    /**
     * 审批任务
     */
    @PostMapping("/approve")
    public void approveTask(@RequestBody ApproveTaskRequest request) {
        workFlowService.approveTask(request.getTaskId(), request.getVariables());
    }

    /**
     * 认领或释放任务
     */
    @PostMapping("/claim")
    public void claimTask(@RequestParam String taskId, @RequestParam(required = false) String userId) {
        workFlowService.claimTask(taskId, userId);
    }

    /**
     * 转派任务
     */
    @PostMapping("/transfer")
    public void transferTask(@RequestParam String taskId, @RequestParam String userId) {
        workFlowService.transferTask(taskId, userId);
    }

    /**
     * 启动流程请求参数
     */
    @Data
    public static class StartProcessRequest {
        /**
         * 流程定义的KEY，例如 "leaveProcess"
         */
        private String procDefKey;
        /**
         * 业务主键，例如 "leave_20240213001"
         */
        private String bizKey;
        /**
         * 启动流程的用户ID
         */
        private String userId;
        /**
         * 其他业务变量，例如 {"level": 1, "days": 3}
         */
        private Map<String, Object> variables;
        /**
         * 申请事项，例如 "离职:luozuyu"
         */
        private String applyItem;
    }

    /**
     * 审批任务请求参数
     */
    @Data
    public static class ApproveTaskRequest {
        /**
         * 任务ID
         */
        private String taskId;
        /**
         * 审批人ID
         */
        private String userId;
        /**
         * 审批人组ID
         */
        private List<String> groupIds;
        /**
         * 审批意见，例如 {"approve": true, "comment": "同意"}
         */
        private Map<String, Object> variables;
    }
}
