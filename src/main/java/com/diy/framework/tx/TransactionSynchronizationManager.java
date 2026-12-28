package com.diy.framework.tx;

import java.sql.Connection;

public class TransactionSynchronizationManager {
    private static final ThreadLocal<Connection> CONNECTION_HOLDER = new ThreadLocal<>();

    public static void bindConnection(Connection connection) {
        CONNECTION_HOLDER.set(connection);
    }

    public static Connection getConnection() {
        return CONNECTION_HOLDER.get();
    }

    public static void unbindConnection() {
        CONNECTION_HOLDER.remove();
    }
}
