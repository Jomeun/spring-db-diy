package com.diy.framework.jdbc.datasource;

import com.diy.app.DriverManagerDataSource;
import com.diy.framework.jdbc.DataSource;
import com.diy.framework.transaction.support.TransactionSynchronizationManager;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

class DataSourceUtilsTest {

    @Test
    void connectionsAreSharedAndReleasedByDataSource() throws SQLException {
        DataSource firstDataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:firstDataSource", "sa", "");
        DataSource secondDataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:secondDataSource", "sa", "");

        try (Connection firstConnection = firstDataSource.getConnection()) {
            TransactionSynchronizationManager.bindResource(firstDataSource, firstConnection);
            try {
                assertThat(DataSourceUtils.getConnection(firstDataSource)).isSameAs(firstConnection);

                try (Connection secondConnection = DataSourceUtils.getConnection(secondDataSource)) {
                    // 다른 DataSource는 첫 번째 커넥션을 사용하지 않는다.
                    assertThat(secondConnection).isNotSameAs(firstConnection);
                    TransactionSynchronizationManager.bindResource(secondDataSource, secondConnection);

                    assertThat(DataSourceUtils.getConnection(secondDataSource)).isSameAs(secondConnection);

                    // 등록된 커넥션은 JdbcTemplate 쪽에서 반납하지 않는다.
                    DataSourceUtils.releaseConnection(firstConnection, firstDataSource);
                    assertThat(firstConnection.isClosed()).isFalse();

                    TransactionSynchronizationManager.unbindResource(firstDataSource);
                    DataSourceUtils.releaseConnection(firstConnection, firstDataSource);
                    assertThat(firstConnection.isClosed()).isTrue();

                    // 한 DataSource를 제거해도 다른 DataSource의 등록은 유지된다.
                    assertThat(TransactionSynchronizationManager.getResource(secondDataSource))
                            .isSameAs(secondConnection);

                    TransactionSynchronizationManager.unbindResource(secondDataSource);
                    DataSourceUtils.releaseConnection(secondConnection, secondDataSource);
                    assertThat(secondConnection.isClosed()).isTrue();
                }
            } finally {
                TransactionSynchronizationManager.unbindResource(firstDataSource);
                TransactionSynchronizationManager.unbindResource(secondDataSource);
            }
        }
    }
}
