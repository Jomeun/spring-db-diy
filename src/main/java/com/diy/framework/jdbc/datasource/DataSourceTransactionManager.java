package com.diy.framework.jdbc.datasource;

import com.diy.framework.jdbc.DataSource;
import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.TransactionStatus;
import com.diy.framework.transaction.support.TransactionSynchronizationManager;

import java.sql.Connection;
import java.sql.SQLException;

public class DataSourceTransactionManager implements PlatformTransactionManager {

    private final DataSource dataSource;

    public DataSourceTransactionManager(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public TransactionStatus getTransaction() {
        Connection connection = null;

        try {
            connection = dataSource.getConnection();
            boolean originalAutoCommit = connection.getAutoCommit();

            connection.setAutoCommit(false);
            TransactionSynchronizationManager.bindResource(dataSource, connection);

            return new TransactionStatus(new JdbcTransaction(connection, originalAutoCommit));
        } catch (SQLException e) {
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException closeException) {
                    e.addSuppressed(closeException);
                }
            }

            throw new IllegalStateException("트랜잭션 시작 실패", e);
        }
    }

    @Override
    public void commit(TransactionStatus status) {
        JdbcTransaction transaction = (JdbcTransaction) status.getTransaction();
        try {
            transaction.connection().commit();
        } catch (SQLException e) {
            throw new IllegalStateException("트랜잭션 커밋 실패", e);
        } finally {
            cleanup(status);
        }
    }

    @Override
    public void rollback(TransactionStatus status) {
        JdbcTransaction transaction = (JdbcTransaction) status.getTransaction();
        try {
            transaction.connection().rollback();
        } catch (SQLException e) {
            throw new IllegalStateException("트랜잭션 롤백 실패", e);
        } finally {
            cleanup(status);
        }
    }

    private void cleanup(TransactionStatus status) {
        TransactionSynchronizationManager.unbindResource(dataSource);

        JdbcTransaction transaction = (JdbcTransaction) status.getTransaction();
        Connection connection = transaction.connection();

        try {
            try {
                connection.setAutoCommit(transaction.originalAutoCommit());
            } finally {
                connection.close();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("트랜잭션 자원 정리 실패", e);
        }
    }

    private record JdbcTransaction(Connection connection, boolean originalAutoCommit) {
    }
}
