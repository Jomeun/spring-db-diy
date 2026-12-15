package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.JdbcTemplate;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Component
public class MemberRepository {

    private final JdbcTemplate jdbcTemplate;

    public MemberRepository(final JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 저장
    public void save(final Member member) throws SQLException {
        final String sql = "insert into member(member_id, money) values (?, ?)";
        jdbcTemplate.update(sql, member.getMemberId(), member.getMoney());
    }

    // 단건조회
    public Member findById(final String memberId) throws SQLException {
        final String sql = "select member_id, money from member where member_id = ?";
        return jdbcTemplate.queryForObject(sql, this::mapRow, memberId);
    }


    // 수정
    public void update(final Member member) throws SQLException {
        final String sql = "update member set money = ? where member_id = ?";
        jdbcTemplate.update(sql, member.getMoney(), member.getMemberId());
    }

    // 삭제
    public void delete(final Member member) throws SQLException {
        final String sql = "delete from member where member_id = ?";
        jdbcTemplate.update(sql, member.getMemberId());
    }

    private Member mapRow(ResultSet rs) throws SQLException {
        return new Member(
                rs.getString("member_id")
                , rs.getInt("money")
        );
    }
}
