package com.diy.framework.tx;

@FunctionalInterface
public interface TransactionalCallback<T> {
    T doInTransaction() throws Exception;
}
