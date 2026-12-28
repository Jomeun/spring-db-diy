package com.diy.framework.tx;

@FunctionalInterface
public interface TransactionalCallbackWithoutResult {
    void doInTransaction() throws Exception;
}
