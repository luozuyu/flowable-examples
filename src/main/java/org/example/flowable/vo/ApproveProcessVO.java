package org.example.flowable.vo;

import lombok.Data;

import java.util.Date;

/**
 * 审批流程
 */
@Data
public class ApproveProcessVO {
    /**
     * 当前节点 (流程当前的进度)
     */
    private String currTask;
    /**
     * 办理人
     */
    private String assignee;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 审批时间
     */
    private Date endTime;
}
