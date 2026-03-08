package org.example.flowable.service;

import org.example.flowable.dto.TaskQueryDTO;
import org.example.flowable.vo.*;

import java.util.List;
import java.util.Map;

/**
 * 工作流服务接口
 */
public interface WorkFlowService {
    /**
     * 我的申请
     *
     * @param dto 查询条件
     * @return 分页结果
     */
    PageVO<ApplyTaskVO> getMyAppliedTasks(TaskQueryDTO dto);

    /**
     * 我的待办
     *
     * @param dto 查询条件
     * @return 分页结果
     */
    PageVO<TodoTaskVO> getMyPendingTasks(TaskQueryDTO dto);

    /**
     * 我的已办
     *
     * @param dto 查询条件
     * @return 分页结果
     */
    PageVO<DoneTaskVO> getMyCompletedTasks(TaskQueryDTO dto);

    /**
     * 审批记录
     *
     * @param procInstId 流程实例ID
     * @return 审批流程
     */
    List<ApproveProcessVO> getApprovalRecords(String procInstId);

    /**
     * 获取流程图
     *
     * @param procInstId 流程实例ID
     * @return 流程图的二进制数据
     */
    byte[] getProcessDiagram(String procInstId);

    /**
     * 启动流程
     *
     * @param userId     启动流程的用户ID
     * @param procDefKey 流程定义的KEY，例如 "leaveProcess"
     * @param bizKey     业务主键，例如 "leave_20240213001"
     * @param variables  其他业务变量
     * @param applyItem  申请事项，例如 "离职:luozuyu"
     * @return 流程实例ID
     */
    String startProcess(String userId, String procDefKey, String bizKey, Map<String, Object> variables, String applyItem);

    /**
     * 终止流程
     *
     * @param procInstId 流程实例ID
     * @param reason     终止原因
     */
    void terminateProcess(String procInstId, String reason);

    /**
     * 审批任务
     *
     * @param taskId    任务ID
     * @param variables 审批意见
     */
    void approveTask(String taskId, Map<String, Object> variables);

    /**
     * 认领或释放任务
     *
     * @param taskId 任务ID
     * @param userId 认领人ID（null表示释放）
     */
    void claimTask(String taskId, String userId);

    /**
     * 转派任务
     *
     * @param taskId 任务ID
     * @param userId 转派人ID
     */
    void transferTask(String taskId, String userId);
}
