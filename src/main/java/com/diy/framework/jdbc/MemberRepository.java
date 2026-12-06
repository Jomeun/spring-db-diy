package com.diy.framework.jdbc;

import com.diy.app.Member;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MemberRepository {

    // 저장
    public void save(final Connection con, final Member member) throws SQLException {
        final String sql = "insert into member(member_id, money) values (?, ?)";
        PreparedStatement statement = null;

        try {
            statement = con.prepareStatement(sql);

            statement.setString(1, member.getMemberId());
            statement.setInt(2, member.getMoney());
            statement.executeUpdate();

            con.commit();
        } catch (Exception e) {
            rollback(con, e);
            throw e;
        } finally {
            closeResources(null, statement, con);
        }
    }

    // 단건조회
    public Member findById(final Connection con, final String memberId) throws SQLException {
        final String sql = "select member_id, money from member where member_id = ?";
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        Member member = null;


        try {
            statement = con.prepareStatement(sql);
            statement.setString(1, memberId);

            resultSet = statement.executeQuery();
            if(resultSet.next()) {
                member = new Member(resultSet.getString("member_id"), resultSet.getInt("money"));
            }

            con.commit();
        } catch (Exception e) {
            rollback(con, e);
            throw e;
        } finally {
            closeResources(resultSet, statement, con);
        }
        return member;
    }


    // 수정
    public void update(final Connection con, final Member member) throws SQLException {
        final String sql = "update member set money = ? where member_id = ?";
        PreparedStatement statement = null;

        try {
            statement = con.prepareStatement(sql);

            statement.setInt(1, member.getMoney());
            statement.setString(2, member.getMemberId());
            statement.executeUpdate();

            con.commit();
        } catch (Exception e) {
            rollback(con, e);
            throw e;
        } finally {
            closeResources(null, statement, con);
        }

    }

    // 삭제
    public void delete(final Connection con, final Member member) throws SQLException {
        final String sql = "delete from member where member_id = ?";
        PreparedStatement statement = null;

        try {
            statement = con.prepareStatement(sql);
            statement.setString(1, member.getMemberId());
            statement.executeUpdate();

            con.commit();
        } catch (Exception e) {
            rollback(con, e);
            throw e;
        } finally {
            closeResources(null, statement, con);
        }
    }

    private void rollback(final Connection connection, final Exception exception) {
        try {
            connection.rollback();
        } catch (Exception e) {
            exception.addSuppressed(e);
        }

    }

    private void closeResources(final ResultSet resultSet, final PreparedStatement statement, final Connection connection) {
        if(resultSet != null) {
            try {
                resultSet.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if(statement != null) {
            try {
                statement.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if(connection != null) {
            try {
                connection.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
