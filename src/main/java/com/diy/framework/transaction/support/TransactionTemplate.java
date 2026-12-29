package com.diy.framework.transaction.support;

import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.TransactionStatus;

public class TransactionTemplate {

    private final PlatformTransactionManager transactionManager;

    public TransactionTemplate(PlatformTransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    public <T> T execute(TransactionalCallback<T> callback) {
        TransactionStatus status = transactionManager.getTransaction();

        T result;

        try {
            result = callback.doInTransaction();
        } catch (Exception e) {
            try {
                transactionManager.rollback(status);
            } catch (RuntimeException rollbackException) {
                e.addSuppressed(rollbackException);
            }

            if (e instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }

            throw new IllegalStateException("트랜잭션 실행 실패", e);
        }

        transactionManager.commit(status);
        return result;
    }

    public void executeWithoutResult(TransactionalCallbackWithoutResult callback) {
        execute(()->{
            callback.doInTransaction();
            return null;
        });
    }
}