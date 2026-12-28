package com.diy.framework.tx;

import java.sql.Connection;

public class TransactionStatus {

    private final Connection connection;
    private final boolean originalAutoCommit;

    TransactionStatus(Connection connection, boolean originalAutoCommit) {
        this.connection = connection;
        this.originalAutoCommit = originalAutoCommit;
    }

    Connection getConnection() {
        return connection;
    }

    boolean getOriginalAutoCommit() {
        return originalAutoCommit;
    }
}