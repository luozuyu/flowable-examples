package org.example.flowable.vo;

import lombok.Data;

import java.util.Date;

/**
 * 我的待办
 */
@Data
public class TodoTaskVO {
    /**
     * 流程实例ID
     */
    private String processInstanceId;
    /**
     * 任务ID
     */
    private String taskId;
    /**
     * 流程名称
     */
    private String processName;
    /**
     * 业务主键
     */
    private String businessKey;
    /**
     * 申请事项
     */
    private String applyItem;
    /**
     * 申请人
     */
    private String apply;
    /**
     * 办理人
     */
    private String assignee;
    /**
     * 当前任务
     */
    private String taskName;
    /**
     * 任务标识
     */
    private String taskKey;
    /**
     * 创建时间
     */
    private Date createTime;
}
