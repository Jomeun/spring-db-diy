package com.diy.app;

import com.diy.framework.jdbc.DataSource;
import com.diy.framework.tx.TransactionSynchronizationManager;

import java.sql.Connection;
import java.sql.SQLException;

public class MemberService {
    private final MemberRepository memberRepository;
    private final DataSource dataSource;

    public MemberService(MemberRepository memberRepository, DataSource dataSource) {
        this.memberRepository = memberRepository;
        this.dataSource = dataSource;
    }


    public void transfer(String fromId, String toId, int money) throws SQLException {
        Connection connection = null;
        boolean originalAutoCommit = true;
        boolean transactionStarted = false;

        try {
            connection = dataSource.getConnection();
            originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            transactionStarted = true;

            TransactionSynchronizationManager.bindConnection(connection);

            final Member from = memberRepository.findById(fromId);
            final Member to = memberRepository.findById(toId);
            memberRepository.update(new Member(fromId, from.getMoney() - money));

            if ("ex".equals(toId)) {
                throw new IllegalStateException("이체 중 예외 발생");
            }

            memberRepository.update(new Member(toId, to.getMoney() + money));
            connection.commit();
        } catch (Exception e) {
            if (transactionStarted) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }
            }
            throw e;
        } finally {
            TransactionSynchronizationManager.unbindConnection();
            if (connection != null) {
                try {
                    if (transactionStarted) {
                        connection.setAutoCommit(originalAutoCommit);
                    }
                } finally {
                    connection.close();
                }
            }
        }
    }
}
