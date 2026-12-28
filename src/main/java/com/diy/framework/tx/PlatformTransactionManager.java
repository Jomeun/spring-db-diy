package com.diy.framework.tx;

public interface PlatformTransactionManager {
    TransactionStatus getTransaction();

    void commit(TransactionStatus status);

    void rollback(TransactionStatus status);
}
