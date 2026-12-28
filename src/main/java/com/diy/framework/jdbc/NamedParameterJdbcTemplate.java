package com.diy.framework.jdbc;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class NamedParameterJdbcTemplate {

    private static final Pattern PARAMETER = Pattern.compile(":(\\w+)");

    private final JdbcTemplate jdbcTemplate;

    public NamedParameterJdbcTemplate(final JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int update(String sql, Map<String, ?> paramMap) {
        return jdbcTemplate.update(createStatementCreator(sql, paramMap));
    }

    public <T> List<T> query(String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) {
        return jdbcTemplate.query(createStatementCreator(sql, paramMap), rowMapper);
    }
    public <T> T queryForObject(String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) {
        return jdbcTemplate.queryForObject(createStatementCreator(sql, paramMap), rowMapper);

    }


    private PreparedStatementCreator createStatementCreator(final String sql, final Map<String, ?> paramMap) {
        final List<Object> args = new ArrayList<>();
        final String parsedSql = PARAMETER.matcher(sql).replaceAll(match -> {
            final String name = match.group(1);
            if (!paramMap.containsKey(name)) {
                throw new IllegalArgumentException("파라미터가 없습니다: " + name);
            }
            args.add(paramMap.get(name));
            return "?";
        });

        return con -> {
            final PreparedStatement statement = con.prepareStatement(parsedSql);
            try {
                for (int i = 0; i < args.size(); i++) {
                    statement.setObject(i + 1, args.get(i));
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
}
