package org.example.flowable.vo;

import lombok.Data;

import java.util.Date;

/**
 * 我的已办
 */
@Data
public class DoneTaskVO {
    /**
     * 流程实例ID
     */
    private String processInstanceId;
    /**
     * 流程定义名称
     */
    private String processName;
    /**
     * 业务主键
     */
    private String businessKey;
    /**
     * 流程实例名称：申请事项
     */
    private String applyItem;
    /**
     * 任务节点
     */
    private String taskNode;
    /**
     * 开始时间
     */
    private Date startTime;
    /**
     * 结束时间
     */
    private Date endTime;
    /**
     * 当前节点 (流程当前的进度)
     */
    private String currNode;
    /**
     * 时长 (毫秒)
     */
    private Long duration;
    /**
     * 状态 (进行中/已完成)
     */
    private String status;
}
