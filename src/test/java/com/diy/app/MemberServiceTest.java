package com.diy.app;

import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.JdbcTemplate;
import com.diy.framework.jdbc.NamedParameterJdbcTemplate;
import com.diy.framework.jdbc.datasource.DataSourceTransactionManager;
import com.diy.framework.transaction.support.TransactionSynchronizationManager;
import com.diy.framework.transaction.support.TransactionTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberServiceTest {

    private DataSource dataSource;
    private MemberRepository memberRepository;
    private MemberService memberService;

    @BeforeEach
    void setUp() throws SQLException {
        dataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:memberServiceTest;DB_CLOSE_DELAY=-1", "sa", "");

        try (Connection connection = dataSource.getConnection();
             PreparedStatement dropTable = connection.prepareStatement("drop table if exists member");
             PreparedStatement createTable = connection.prepareStatement("""
                     create table member (
                         member_id varchar(20) not null primary key,
                         money int not null default 0
                     )
                     """)) {
            dropTable.executeUpdate();
            createTable.executeUpdate();
        }

        NamedParameterJdbcTemplate jdbcTemplate =
                new NamedParameterJdbcTemplate(new JdbcTemplate(dataSource));
        memberRepository = new MemberRepository(jdbcTemplate);
        TransactionTemplate transactionTemplate =
                new TransactionTemplate(new DataSourceTransactionManager(dataSource));
        memberService = new MemberService(memberRepository, transactionTemplate);
    }

    @Test
    void transferCommitsBothBalances() throws SQLException {
        memberRepository.save(new Member("memberA", 10000));
        memberRepository.save(new Member("memberB", 10000));

        memberService.transfer("memberA", "memberB", 1000);

        assertThat(TransactionSynchronizationManager.getResource(dataSource)).isNull();
        assertThat(memberRepository.findById("memberA").getMoney()).isEqualTo(9000);
        assertThat(memberRepository.findById("memberB").getMoney()).isEqualTo(11000);
    }

    @Test
    void transferRollsBackWhenRecipientIsEx() throws SQLException {
        memberRepository.save(new Member("memberA", 10000));
        memberRepository.save(new Member("ex", 10000));

        assertThatThrownBy(() -> memberService.transfer("memberA", "ex", 1000))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("이체 중 예외 발생");

        assertThat(TransactionSynchronizationManager.getResource(dataSource)).isNull();
        assertThat(memberRepository.findById("memberA").getMoney()).isEqualTo(10000);
        assertThat(memberRepository.findById("ex").getMoney()).isEqualTo(10000);
    }
}
