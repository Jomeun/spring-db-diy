package com.diy.framework.transaction.support;

@FunctionalInterface
public interface TransactionalCallbackWithoutResult {
    void doInTransaction() throws Exception;
}
