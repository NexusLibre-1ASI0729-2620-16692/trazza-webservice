package com.trazza.trazzawebservice.shared;

import com.trazza.trazzawebservice.shared.interfaces.rest.HealthController;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HealthControllerTest {

    @Test
    void isHealthyWhenTheDatabaseAnswers() throws SQLException {
        var dataSource = mock(DataSource.class);
        var connection = mock(Connection.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.isValid(anyInt())).thenReturn(true);

        var response = new HealthController(dataSource).getHealth();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("healthy", response.getBody().status());
        assertEquals("connected", response.getBody().database());
    }

    @Test
    void isUnavailableWhenTheDatabaseIsUnreachable() throws SQLException {
        var dataSource = mock(DataSource.class);
        when(dataSource.getConnection()).thenThrow(new SQLException("down"));

        var response = new HealthController(dataSource).getHealth();

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertEquals("unreachable", response.getBody().database());
    }
}
