package org.observer.services;

import com.fazecast.jSerialComm.SerialPort;
import com.fazecast.jSerialComm.SerialPortInvalidPortException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.observer.config.SystemPort;
import org.observer.model.ObserverEntity;
import org.observer.model.RecordEntity;
import org.observer.model.SensorEntity;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;


@Component
@Scope(value = "singleton")
@ConfigurationProperties(prefix = "communicator-settings")
@RequiredArgsConstructor
public class Communicator {


    public final static int SAMPLING_PERIOD_PER_SENSOR = 100; // micro s

    public final static String DELIMITER =" ";

    public final static Character TERMINATOR = '<';

    private final Logger logger = LogManager.getLogger(Communicator.class);

    private final Marker historyMarker = MarkerManager.getMarker("history");


    @Setter
    private SystemPort port;

    private SerialPort serialPort;

    @Setter
    @Getter
    private int portIsOpen = -1;


    public int getAccessToPort(SystemPort systemPort) throws SerialPortInvalidPortException
                                                                    , NullPointerException {

        if (systemPort.isReady()) {
            serialPortInit(systemPort);
        } else {
            serialPortInit(port);
        }
        return startCommunicating();
    }


    private void serialPortInit(SystemPort systemPort){
        try {
            serialPort = SerialPort.getCommPort(systemPort.getName());
        } catch (SerialPortInvalidPortException ex) {
            logger.error(historyMarker,"serialPort {} didn't open"
                    , systemPort.getName());
        }

        serialPort.setBaudRate(systemPort.getBaudRate());
        serialPort.setNumDataBits(systemPort.getDataBits());
        serialPort.setNumStopBits(systemPort.getStopBits());
        serialPort.setParity(systemPort.getParity());
    }

    private int startCommunicating() {
        if (serialPort.isOpen()) {
            serialPort.closePort();
        }
        portIsOpen = serialPort.openPort()? 1: 0;
        return portIsOpen;
    }

    public int stopCommunicating() {
        if (serialPort.isOpen()) {
            portIsOpen = serialPort.closePort() ? -1 : 1;
            logger.info(historyMarker, "serialPort {} is close"
                    , serialPort.getSystemPortName());
        } else {
            portIsOpen = -1;
        }
        return portIsOpen;
    }

    public void sendCommandToArduino(Long commandNumber, Integer transmittedValue) {
        int capacity = commandNumber.BYTES + transmittedValue.BYTES + TERMINATOR.BYTES;
        byte[] bytes = ByteBuffer.allocate(capacity).putLong(commandNumber)
                .putInt(transmittedValue).putChar(TERMINATOR).array();

        serialPort.setComPortTimeouts(SerialPort.TIMEOUT_WRITE_BLOCKING, 0, 0);
        serialPort.writeBytes(bytes, bytes.length);

        logger.info(historyMarker, "transmitted data(in bytes) {} has been sent to Arduino"
                , arrayToString(bytes, DELIMITER));
    }

    public long getCommandNumber(Byte modeNumber, List<String> sensorsPinsList) {

        byte[] pinsNumbers = new byte[sensorsPinsList.size() + 1];
        pinsNumbers[0] = -1;
        for (int i = 1; i < pinsNumbers.length; i++) {
            String pins = sensorsPinsList.get(i - 1);
            if (!pins.contains(DELIMITER)) {
                pinsNumbers[i] = Byte.valueOf(pins);
            } else {
                String[] twoPins = pins.split(DELIMITER);
                byte firstPin = Byte.valueOf(twoPins[0]);
                byte secondPin = Byte.valueOf(twoPins[1]);
                pinsNumbers[i] = Byte.compare(firstPin, secondPin) == 1? firstPin: secondPin;
            }
        }


        pinsNumbers[0] = Byte.MAX_VALUE;
        Collections.reverse(Arrays.asList(pinsNumbers));
        Arrays.asList(pinsNumbers);
        pinsNumbers[0] = modeNumber;
        return Long.valueOf(arrayToString(pinsNumbers, ""));
    }


    public int determineAndSendCommandToArduino(List<ObserverEntity> observerEntityList, double scanTime) {

        Commands command = determineCommandByAmountOfObservers(observerEntityList.size());

        List<String> arduinoPins = observerEntityList.stream()
                .map(ObserverEntity::getArduinoPins).collect(Collectors.toList());

        Long cmdNumber = getCommandNumber(command.getModeNumber(),arduinoPins);

        int amountOfRecordsPerSensor =
                calculateAmountOfRecordsOfOneSensorPerScanTime(scanTime, observerEntityList.size());

        logger.info(historyMarker, "cmdNumber {} and amountOfRecordsPerSensor {} is calculated"
                , cmdNumber, amountOfRecordsPerSensor);

        sendCommandToArduino(cmdNumber, amountOfRecordsPerSensor);

        return amountOfRecordsPerSensor;
    }

    private Commands determineCommandByAmountOfObservers(int amountOfObservers) {
        return Arrays.stream(Commands.values())
                .filter( c -> c.getModeNumber() == amountOfObservers).findFirst().orElse(Commands.BLINK);
    }

    private int calculateAmountOfRecordsOfOneSensorPerScanTime(double scanTime, int amountOfObservers){
        return (int) Math.floor(scanTime * 1000 / (SAMPLING_PERIOD_PER_SENSOR * amountOfObservers));
    }



    public RecordEntity[][] getRecords(List<ObserverEntity> observersSortedByArduinoPins, int amountOfRecordsPerSensor) {

        int amountOfSensors = observersSortedByArduinoPins.size();
        int amountOfBytesOfRecords = observersSortedByArduinoPins.stream()
                .mapToInt(entity -> (entity.getId().getSensorEntity().getSignalType().getValueInBytes() + Short.BYTES))
                .sum() * amountOfRecordsPerSensor;

        byte[] readBuffer= getDataFromArduino(amountOfBytesOfRecords, port.getReadTimeout());
        ByteBuffer bf = ByteBuffer.wrap(readBuffer);

        RecordEntity[][] recordEntities = new RecordEntity[amountOfSensors][amountOfRecordsPerSensor];
        for (int j = 0; j < amountOfRecordsPerSensor; j++) {
            for (int i = 0; i < amountOfSensors; i++) {
                recordEntities[i][j] = createRecordEntity(bf, j
                        , observersSortedByArduinoPins.get(i).getId().getSensorEntity());
            }
        }

        logger.info(historyMarker, " Data from arduino has been converted into records:");
        Arrays.stream(recordEntities)
                .forEach(records -> logger.info(historyMarker, "\t{}", Arrays.toString(records)));

        return recordEntities;
    }

    private byte[] getDataFromArduino(int bytesToRead, int readTimeout) {

        byte[] readBuffer = new byte[bytesToRead];
        serialPort.setComPortTimeouts(SerialPort.TIMEOUT_READ_BLOCKING, readTimeout, 0);
        serialPort.readBytes(readBuffer, bytesToRead);
        serialPort.flushIOBuffers();

        logger.info(historyMarker, "Received data from arduino with a length {}", readBuffer.length);
        return readBuffer;
    }

    private RecordEntity createRecordEntity(ByteBuffer bf, int sequenceNumber, SensorEntity sensor) {
        RecordEntity recordEntity = new RecordEntity();
        recordEntity.setSequenceNumber(sequenceNumber);
        recordEntity.setPeriod((bf.getShort() & 0xFFFF));
        recordEntity.setValue((bf.getShort() & 0xFFFF));
        recordEntity.setSensorEntity(sensor);
        return recordEntity;
    }

    private String arrayToString(byte[] array, String delimiter) {
        StringBuilder outBuffer = new StringBuilder();
        for (byte b: array) {
            outBuffer.append(delimiter);
            outBuffer.append(b);
        }
        return outBuffer.toString();
    }

    public String getSystemPortName() {
        return serialPort.getSystemPortName();
    }

    public int getBaudRate() {
        return serialPort.getBaudRate();
    }

    public int getDataBits() {
        return serialPort.getNumDataBits();
    }

    public int getStopBits() {
        return serialPort.getNumStopBits();
    }

    public int getParity() {
        return serialPort.getParity();
    }


    @Override
    public String toString() {
        return "Communicator{" +
                "port=" + port +
                ", serialPort=" + serialPort +
                '}';
    }

}
