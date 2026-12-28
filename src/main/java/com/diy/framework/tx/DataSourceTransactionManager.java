package com.diy.framework.tx;

import com.diy.framework.jdbc.DataSource;

import java.sql.Connection;
import java.sql.SQLException;

public class DataSourceTransactionManager implements PlatformTransactionManager{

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
            TransactionSynchronizationManager.bindConnection(connection);

            return new TransactionStatus(connection, originalAutoCommit);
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
        try {
            status.getConnection().commit();
        } catch (SQLException e) {
            throw new IllegalStateException("트랜잭션 커밋 실패", e);
        } finally {
            cleanup(status);
        }
    }

    @Override
    public void rollback(TransactionStatus status) {
        try {
            status.getConnection().rollback();
        } catch (SQLException e) {
            throw new IllegalStateException("트랜잭션 롤백 실패", e);
        } finally {
            cleanup(status);
        }
    }

    private void cleanup(TransactionStatus status) {
        TransactionSynchronizationManager.unbindConnection();

        Connection connection = status.getConnection();

        try {
            try {
                connection.setAutoCommit(status.getOriginalAutoCommit());
            } finally {
                connection.close();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("트랜잭션 자원 정리 실패", e);
        }
    }
}
