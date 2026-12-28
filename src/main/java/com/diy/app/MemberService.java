package com.diy.app;

import com.diy.framework.tx.PlatformTransactionManager;
import com.diy.framework.tx.TransactionStatus;

import java.sql.SQLException;

public class MemberService {
    private final MemberRepository memberRepository;
    private final PlatformTransactionManager transactionManager;

    public MemberService(MemberRepository memberRepository, PlatformTransactionManager transactionManager) {
        this.memberRepository = memberRepository;
        this.transactionManager = transactionManager;
    }


    public void transfer(String fromId, String toId, int money) throws SQLException {
        TransactionStatus status = transactionManager.getTransaction();

        try {
            final Member from = memberRepository.findById(fromId);
            final Member to = memberRepository.findById(toId);
            memberRepository.update(new Member(fromId, from.getMoney() - money));

            if ("ex".equals(toId)) {
                throw new IllegalStateException("이체 중 예외 발생");
            }

            memberRepository.update(new Member(toId, to.getMoney() + money));
        } catch (Exception e) {
            try {
                transactionManager.rollback(status);
            } catch (RuntimeException runtimeException) {
                e.addSuppressed(runtimeException);
            }
            throw e;
        }

        transactionManager.commit(status);
    }
}
