package com.sbwork.config;

import org.aspectj.lang.annotation.Aspect;
import org.springframework.aop.Advisor;
import org.springframework.aop.aspectj.AspectJExpressionPointcut;
import org.springframework.aop.support.DefaultPointcutAdvisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.interceptor.DefaultTransactionAttribute;
import org.springframework.transaction.interceptor.NameMatchTransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;

import javax.annotation.Resource;

/**
 * 加入自动事务
 * @author sbjw
 */
@Aspect
@Configuration
public class TransactionAdviceConfig {
    private static final String AOP_POINTCUT_EXPRESSION = "execution(* com.sbwork..service..*(..))";

    @Resource(name = "transactionManager")
    private PlatformTransactionManager transactionManager;

    @Bean
    public TransactionInterceptor txAdvice() {
        DefaultTransactionAttribute txAttrRequire = new DefaultTransactionAttribute();
        txAttrRequire.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);

        DefaultTransactionAttribute txAttrReadOnly = new DefaultTransactionAttribute();
        txAttrReadOnly.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
        txAttrReadOnly.setReadOnly(true);

        NameMatchTransactionAttributeSource source = new NameMatchTransactionAttributeSource();
        source.addTransactionalMethod("add*", txAttrRequire);
        source.addTransactionalMethod("save*", txAttrRequire);
        source.addTransactionalMethod("commit*", txAttrRequire);
        source.addTransactionalMethod("remove*", txAttrRequire);
        source.addTransactionalMethod("delete*", txAttrRequire);
        source.addTransactionalMethod("update*", txAttrRequire);
        source.addTransactionalMethod("create*", txAttrRequire);
        source.addTransactionalMethod("exec*", txAttrRequire);
        source.addTransactionalMethod("set*", txAttrRequire);
        source.addTransactionalMethod("get*", txAttrReadOnly);
        source.addTransactionalMethod("query*", txAttrReadOnly);
        source.addTransactionalMethod("find*", txAttrReadOnly);
        source.addTransactionalMethod("list*", txAttrReadOnly);
        source.addTransactionalMethod("count*", txAttrReadOnly);
        return new TransactionInterceptor(transactionManager, source);
    }

    @Bean
    public Advisor txAdviceAdvisor() {
        AspectJExpressionPointcut pointcut = new AspectJExpressionPointcut();
        pointcut.setExpression(AOP_POINTCUT_EXPRESSION);
        return new DefaultPointcutAdvisor(pointcut, txAdvice());
    }
}
