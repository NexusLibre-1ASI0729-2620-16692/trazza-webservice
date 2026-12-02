package com.trazza.trazzawebservice.execution;

import com.trazza.trazzawebservice.execution.domain.model.aggregates.IotDevice;
import com.trazza.trazzawebservice.execution.domain.model.valueobjects.IotDeviceStatus;
import com.trazza.trazzawebservice.execution.infrastructure.persistence.jpa.repositories.IotDeviceRepository;
import com.trazza.trazzawebservice.execution.infrastructure.persistence.jpa.seeding.IotDeviceSeeder;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class IotDeviceSeederTest {

    @Test
    @SuppressWarnings("unchecked")
    void seedsTwentySimulatedDevicesWhenTheStockIsEmpty() {
        var repository = mock(IotDeviceRepository.class);
        when(repository.count()).thenReturn(0L);

        new IotDeviceSeeder(repository).run(null);

        ArgumentCaptor<List<IotDevice>> captor = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(captor.capture());
        var devices = captor.getValue();
        assertEquals(IotDeviceSeeder.SIMULATED_DEVICE_COUNT, devices.size());
        assertEquals("SIM-IOT-001", devices.getFirst().getSerialNumber());
        assertEquals("SIM-IOT-020", devices.getLast().getSerialNumber());
        assertTrue(devices.stream().allMatch(device -> device.getStatus() == IotDeviceStatus.AVAILABLE));
    }

    @Test
    void keepsTheStockWhenDevicesAlreadyExist() {
        var repository = mock(IotDeviceRepository.class);
        when(repository.count()).thenReturn(3L);

        new IotDeviceSeeder(repository).run(null);

        verify(repository, never()).saveAll(any());
    }
}
