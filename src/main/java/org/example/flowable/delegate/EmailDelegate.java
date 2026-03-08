package org.example.flowable.delegate;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;

@Slf4j
public class EmailDelegate implements JavaDelegate {
    @Override
    public void execute(DelegateExecution delegateExecution) {
        String businessKey = delegateExecution.getProcessInstanceBusinessKey();
        log.info("EmailDelegate execute start, businessKey: {}", businessKey);
    }
}
