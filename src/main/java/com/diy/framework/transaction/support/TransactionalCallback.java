package com.diy.framework.transaction.support;

@FunctionalInterface
public interface TransactionalCallback<T> {
    T doInTransaction() throws Exception;
}
