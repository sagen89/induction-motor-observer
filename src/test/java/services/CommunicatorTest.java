package services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.observer.services.Commands;
import org.observer.services.Communicator;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CommunicatorTest {

    Communicator communicator;

    @BeforeEach
    void beforeEach() {
        communicator = new Communicator();
    }

    @Test
    void sendCommandToArduino() {
    }

    @Test
    void getCommandNumber_blink() {
        List<String> sensorsPinsList = new ArrayList<>();

        Long commandNumber = communicator.getCommandNumber(Commands.BLINK.getModeNumber(), sensorsPinsList);

        assertEquals(101L, commandNumber);
    }

    @Test
    void getCommandNumber_one_sensor_with_two_pins() {
        List<String> sensorsPinsList = List.of("18 19");

        Long commandNumber = communicator.getCommandNumber((byte) 1, sensorsPinsList);

        assertEquals(119L, commandNumber);
    }

    @Test
    void getCommandNumber_two_sensor_with_two_pins() {
        List<String> sensorsPinsList = List.of("6 5", "18 19");

        Long commandNumber = communicator.getCommandNumber((byte) 1, sensorsPinsList);

        assertEquals(1619L, commandNumber);
    }

}