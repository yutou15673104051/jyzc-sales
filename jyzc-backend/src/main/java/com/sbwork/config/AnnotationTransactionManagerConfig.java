package com.sbwork.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.TransactionManagementConfigurer;

/**
 * 容器中存在多个 {@link PlatformTransactionManager} 时，
 * 指定 {@code @Transactional} 使用名称固定的 {@code transactionManager}。
 */
@Configuration
public class AnnotationTransactionManagerConfig implements TransactionManagementConfigurer {

    private final PlatformTransactionManager transactionManager;

    public AnnotationTransactionManagerConfig(
            @Qualifier("transactionManager") PlatformTransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    @Override
    public PlatformTransactionManager annotationDrivenTransactionManager() {
        return transactionManager;
    }
}
