package com.trazza.trazzawebservice.execution.infrastructure.persistence.jpa.seeding;

import com.trazza.trazzawebservice.execution.domain.model.aggregates.IotDevice;
import com.trazza.trazzawebservice.execution.infrastructure.persistence.jpa.repositories.IotDeviceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.LongStream;

/**
 * Fills the IoT device stock with simulated devices ({@code SIM-IOT-001} to {@code SIM-IOT-020}) when it is empty,
 * so plans with IoT monitoring can be subscribed.
 */
@Component
public class IotDeviceSeeder implements ApplicationRunner {

    public static final int SIMULATED_DEVICE_COUNT = 20;

    private static final Logger LOGGER = LoggerFactory.getLogger(IotDeviceSeeder.class);

    private final IotDeviceRepository iotDeviceRepository;

    public IotDeviceSeeder(IotDeviceRepository iotDeviceRepository) {
        this.iotDeviceRepository = iotDeviceRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        if (iotDeviceRepository.count() > 0) return;

        var devices = LongStream.rangeClosed(1, SIMULATED_DEVICE_COUNT)
                .mapToObj(number -> new IotDevice(number, "SIM-IOT-%03d".formatted(number)))
                .toList();
        iotDeviceRepository.saveAll(devices);
        LOGGER.info("Seeded {} simulated IoT devices", devices.size());
    }
}
