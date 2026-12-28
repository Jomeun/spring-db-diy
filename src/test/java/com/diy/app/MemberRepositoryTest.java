package com.diy.app;

import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.JdbcTemplate;
import com.diy.framework.jdbc.NamedParameterJdbcTemplate;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

public class MemberRepositoryTest {
    @Test
    void memberRepositoryTest() throws SQLException {
        DataSource dataSource = new DataSourceConfig().dataSource();
        
        // 0.테이블 생성
        try (Connection con = dataSource.getConnection();
             PreparedStatement dropTable = con.prepareStatement("drop table if exists member");
             PreparedStatement createTable = con.prepareStatement("""
                     create table member (
                         member_id varchar(20) not null primary key,
                         money int not null default 0
                     )
                     """)) {
            dropTable.executeUpdate();
            createTable.executeUpdate();
        }

        // namedParameterJdbc
        NamedParameterJdbcTemplate jdbcTemplate =
                new NamedParameterJdbcTemplate(new JdbcTemplate(dataSource));
        MemberRepository repository = new MemberRepository(jdbcTemplate);
        Member member = new Member("memberA", 10000);

        // 1. save
        repository.save(member);
        Member foundMember = repository.findById(member.getMemberId());
        assertThat(foundMember).isNotNull();
        assertThat(foundMember.getMemberId()).isEqualTo("memberA");
        assertThat(foundMember.getMoney()).isEqualTo(10000);

        // 2. update
        member.setMoney(20000);
        repository.update(member);
        Member updatedMember = repository.findById(member.getMemberId());
        assertThat(updatedMember).isNotNull();
        assertThat(updatedMember.getMoney()).isEqualTo(20000);

        // 3. delete
        repository.delete(member);
        Member deletedMember = repository.findById(member.getMemberId());
        assertThat(deletedMember).isNull();
    }
}
