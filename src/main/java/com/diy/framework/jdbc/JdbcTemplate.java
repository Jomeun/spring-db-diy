package com.diy.framework.jdbc;

import com.diy.framework.tx.TransactionSynchronizationManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcTemplate {
    private final DataSource dataSource;

    public JdbcTemplate(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public int update(final PreparedStatementCreator psc) {
        return execute(psc, PreparedStatement::executeUpdate);
    }

    public int update(String sql, Object... args) {
        return update(createStatementCreator(sql, args));
    }

    public <T> List<T> query(String sql, RowMapper<T> rowMapper, Object... args) {
        return query(createStatementCreator(sql, args), rowMapper);
    }


    public <T> T queryForObject(String sql, RowMapper<T> rowMapper, Object... args) {
        return queryForObject(createStatementCreator(sql, args), rowMapper);
    }

    public <T> T queryForObject(final PreparedStatementCreator psc, final RowMapper<T> rowMapper) {
        List<T> results = query(psc, rowMapper);

        if(results.size() == 0) {
            return null;
        }

        if(results.size() > 1) {
            throw new IllegalStateException("단건 조회 결과가 2행 이상입니다.");
        }

        return results.getFirst();

    }

    public <T> List<T> query(final PreparedStatementCreator psc, final RowMapper<T> rowMapper) {
        return execute(psc, statement -> {
            try (final ResultSet resultSet = statement.executeQuery()) {
                final List<T> results = new ArrayList<>();
                int rowNum = 0;
                while (resultSet.next()) {
                    results.add(rowMapper.mapRow(resultSet, rowNum++));
                }
                return results;
            }
        });

    }

    private <T> T execute(final PreparedStatementCreator psc, final PreparedStatementCallback<T> action) {
        Connection con = null;
        PreparedStatement statement = null;
        boolean transactional = false;
        try {
            con = TransactionSynchronizationManager.getConnection();

            transactional = con != null;

            if (!transactional) {
                con = dataSource.getConnection();
            }
            statement = psc.createPreparedStatement(con);
            return action.doInPreparedStatement(statement);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            closeResources(null, statement, transactional ? null : con);
        }
    }



    private PreparedStatementCreator createStatementCreator(String sql, Object... args) {
        return con -> {
            PreparedStatement statement = con.prepareStatement(sql);

            try {
                for (int i = 0; i < args.length; i++) {
                    statement.setObject(i + 1, args[i]);
                }
                return statement;
            } catch (SQLException e) {
                try {
                    statement.close();
                } catch (SQLException closeException) {
                    e.addSuppressed(closeException);
                }
                throw e;
            }
        };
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

    @FunctionalInterface
    private interface PreparedStatementCallback<T> {
        T doInPreparedStatement(PreparedStatement statement) throws SQLException;
    }


}
