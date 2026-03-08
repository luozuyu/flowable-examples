package org.example.flowable.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 查询任务DTO
 */
@Data
public class TaskQueryDTO {
    /**
     * 用户ID
     */
    private String userId;
    /**
     * 用户组ID
     */
    private List<String> groupIds;
    /**
     * 流程定义名称
     */
    private String procName;
    /**
     * 流程实例名称：申请事项
     */
    private String applyItem;
    /**
     * 开始时间
     */
    private Date startTime;
    /**
     * 结束时间
     */
    private Date endTime;
    /**
     * 页码
     */
    private int page;
    /**
     * 每页大小
     */
    private int size;
}
