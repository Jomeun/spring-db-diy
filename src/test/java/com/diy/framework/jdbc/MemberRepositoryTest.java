package com.diy.framework.jdbc;

import com.diy.app.Member;
import org.junit.jupiter.api.Test;

import java.sql.*;

import static org.assertj.core.api.Assertions.assertThat;

public class MemberRepositoryTest {
    @Test
    void memberRepositoryTest() throws SQLException {
        Connection conn = null;
        PreparedStatement query = null;

        // 0.테이블 생성
        try {
            conn = DriverManager.getConnection(ConnectionConst.H2_URL+";DB_CLOSE_DELAY=-1", ConnectionConst.H2_USERNAME, ConnectionConst.H2_PASSWORD);

            query = conn.prepareStatement("drop table if exists member;");
            query.executeUpdate();
            query.close();

            query = conn.prepareStatement("create table member\n" +
                    "(\n" +
                    "    member_id varchar(20) not null,\n" +
                    "    money     int         not null default 0,\n" +
                    "    primary key (member_id)\n" +
                    ");");
            query.executeUpdate();
            query.close();
        } finally {
            if (query != null) {
                try {
                    query.close();
                } catch (Exception e){
                    e.printStackTrace();
                }
            }
            if (conn != null) {
                try {
                    conn.close();
                } catch (Exception e){
                    e.printStackTrace();
                }
            }
        }

        MemberRepository repository = new MemberRepository();
        Member member = new Member("memberA", 10000);

        // 1. save
        repository.save(getConnection(), member);
        Member foundMember = repository.findById(getConnection(), member.getMemberId());
        assertThat(foundMember).isNotNull();
        assertThat(foundMember.getMemberId()).isEqualTo("memberA");
        assertThat(foundMember.getMoney()).isEqualTo(10000);

        // 2. update
        member.setMoney(20000);
        repository.update(getConnection(), member);
        Member updatedMember = repository.findById(getConnection(), member.getMemberId());
        assertThat(updatedMember).isNotNull();
        assertThat(updatedMember.getMoney()).isEqualTo(20000);

        // 3. delete
        repository.delete(getConnection(), member);
        Member deletedMember = repository.findById(getConnection(), member.getMemberId());
        assertThat(deletedMember).isNull();
    }

    private Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(ConnectionConst.H2_URL + ";DB_CLOSE_DELAY=-1", ConnectionConst.H2_USERNAME, ConnectionConst.H2_PASSWORD);
        try {
            conn.setAutoCommit(false);
            return conn;
        } catch (SQLException e) {
            try {
                conn.close();
            } catch (SQLException closeException) {
                e.addSuppressed(closeException);
            }
            throw e;
        }
    }
}
