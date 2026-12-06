package com.diy.framework.jdbc;


import com.diy.framework.context.annotation.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@Component
public class DriverManagerDataSource implements DataSource {

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                ConnectionConst.H2_URL
                , ConnectionConst.H2_USERNAME
                , ConnectionConst.H2_PASSWORD
        );
    }
}
