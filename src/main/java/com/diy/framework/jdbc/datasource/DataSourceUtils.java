package com.diy.framework.jdbc.datasource;

import com.diy.framework.jdbc.DataSource;
import com.diy.framework.transaction.support.TransactionSynchronizationManager;

import java.sql.Connection;
import java.sql.SQLException;

public final class DataSourceUtils {

    private DataSourceUtils() {
    }

    public static Connection getConnection(DataSource dataSource) throws SQLException {
        Connection connection =
                (Connection) TransactionSynchronizationManager.getResource(dataSource);
        return connection != null ? connection : dataSource.getConnection();
    }

    public static void releaseConnection(Connection connection, DataSource dataSource) throws SQLException {
        if (connection == null
                || TransactionSynchronizationManager.getResource(dataSource) == connection) {
            return;
        }
        connection.close();
    }
}
