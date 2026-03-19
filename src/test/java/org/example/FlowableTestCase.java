package org.example;

import lombok.extern.slf4j.Slf4j;
import org.example.flowable.dto.TaskQueryDTO;
import org.example.flowable.service.WorkFlowService;
import org.example.flowable.vo.ApplyTaskVO;
import org.example.flowable.vo.ApproveProcessVO;
import org.example.flowable.vo.DoneTaskVO;
import org.example.flowable.vo.TodoTaskVO;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class FlowableTestCase {
    @Resource
    WorkFlowService workFlowService;

    @Test
    void test_00() throws InterruptedException {
        String instId = workFlowService.startProcess("luozuyu", "leave", "leave_20250610001", Map.of("level", 1), "level-1:luozuyu:离职");
        log.info("instId={}", instId);
        Thread.sleep(1000);
    }

    @Test
    void test_01() {
        TaskQueryDTO dto = new TaskQueryDTO();
        dto.setPage(1);
        dto.setSize(10);
        dto.setGroupIds(List.of("zhuguan"));
        List<TodoTaskVO> todoTaskVOList = workFlowService.getMyPendingTasks(dto).getRecords();
        log.info("todoTaskVOList: {}", todoTaskVOList);
        if (!todoTaskVOList.isEmpty()) {
            TodoTaskVO vo = todoTaskVOList.getFirst();
            workFlowService.claimTask(vo.getTaskId(), null);
            workFlowService.approveTask(vo.getTaskId(), Map.of("approve", false));
        }

        dto.setUserId("zongjian");
        todoTaskVOList = workFlowService.getMyPendingTasks(dto).getRecords();
        log.info("todoTaskVOList: {}", todoTaskVOList);
        if (!todoTaskVOList.isEmpty()) {
            TodoTaskVO vo = todoTaskVOList.getFirst();
            workFlowService.approveTask(vo.getTaskId(), Map.of("approve", true));
        }
    }

    @Test
    void test_02() {
        TaskQueryDTO dto = new TaskQueryDTO();
        dto.setPage(1);
        dto.setSize(10);
        dto.setUserId("zongjian");

        List<DoneTaskVO> doneTaskVOList = workFlowService.getMyCompletedTasks(dto).getRecords();
        log.info("doneTaskVOList: {}", doneTaskVOList);
    }

    @Test
    void test_03() {
        TaskQueryDTO dto = new TaskQueryDTO();
        dto.setPage(1);
        dto.setSize(10);
        dto.setUserId("luozuyu");

        List<ApplyTaskVO> applyTaskVOList = workFlowService.getMyAppliedTasks(dto).getRecords();
        log.info("applyTaskVOList: {}", applyTaskVOList);

        String procInstId = applyTaskVOList.getFirst().getProcessInstanceId();
        try (FileOutputStream outputStream = new FileOutputStream("/Users/luoyu/Downloads/leave_2026.png")) {
            byte[] diagram = workFlowService.getProcessDiagram(procInstId);
            outputStream.write(diagram);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        for (ApplyTaskVO taskVO : applyTaskVOList) {
            List<ApproveProcessVO> processVOList = workFlowService.getApprovalRecords(taskVO.getProcessInstanceId());
            log.info("processVOList: {}", processVOList);
        }
    }
}
