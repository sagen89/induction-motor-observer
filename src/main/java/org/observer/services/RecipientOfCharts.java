package org.observer.services;

import lombok.RequiredArgsConstructor;
import org.apache.commons.math3.exception.NonMonotonicSequenceException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.hibernate.Session;
import org.observer.dto.predict.PredictTime;
import org.observer.dto.scanning.ScanTime;
import org.observer.model.*;
import org.observer.repositories.MonitoringSystemDAO;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Scope(value = "singleton")
@RequiredArgsConstructor
public class RecipientOfCharts {

    private final Logger logger = LogManager.getLogger(RecipientOfCharts.class);

    private final Marker historyMarker = MarkerManager.getMarker("history");

    private final MonitoringSystemDAO monitoringSystemDAO;

    private final RecordsHandler recordsHandler;

    private final Communicator communicator;

    private MonitoringSystemEntity monitoringSystemEntity;


    private List<ObserverEntity> observersSortedByArduinoPins;

    public boolean setObserversByMonitoringSystemEntity(int id) {
        boolean find;
        Session session = monitoringSystemDAO.getSession();

        monitoringSystemEntity =  monitoringSystemDAO.findById(session, id);

        if (monitoringSystemEntity == null) {
            logger.info(historyMarker, " monitoring system entity with the number={} was not found", id);
            find =  false;
        } else {

            observersSortedByArduinoPins = monitoringSystemEntity.getObserverEntitySet().stream().sorted(this::compareObserverEntities).collect(Collectors.toList());

            logger.info(historyMarker, "find entity: {}", monitoringSystemEntity);

            observersSortedByArduinoPins.
                    forEach(o -> logger.info(historyMarker, "find entity: {} with sensor: {}",
                            o, o.getId().getSensorEntity()));
            find = true;
        }

        session.close();
        return find;
    }


    public Object[][] getGoogleLineCharts(ScanTime time, boolean requestNewData) {
        double measurementTime = time.getScanTime();

        if (measurementTime == 0) {
            return new Object[1][1];
        }

        if (!requestNewData) {
            return recordsHandler.getGoogleLineCharts();
        }

        requestDataAndConvertToRecords(measurementTime);
        boolean convert = true;
        try {
            if (time.getClass().equals(ScanTime.class)) {
                recordsHandler.performConversion();
            } else {
                recordsHandler.performConversion(((PredictTime) time).getId());
            }

        } catch (NonMonotonicSequenceException ex) {
            convert = false;
        }

        return convert? recordsHandler.getGoogleLineCharts() : new Object[1][1];
    }

    public Object[][] getGoogleLineCharts(ScanTime time) {
        return getGoogleLineCharts(time, false);
    }

    public RecordsHandler.InterpolatedLineChartsWithHeader getInterpolatedLineChartsWithHeader() {
        return recordsHandler.new InterpolatedLineChartsWithHeader();
    }

    public Object[][] getSeriesDataForPrediction() {
        return recordsHandler.getSeriesDataOfPredictor();
    }

    public Map<String, Double> getKindOfValueAndScaleMap() {
        return observersSortedByArduinoPins.stream()
                .collect(Collectors.toMap(
                        o -> o.getMeasuringVariableType().getDisplayValue(),
                        o -> o.getId().getSensorEntity().getScale())
                );
    }
    public String getRMS(String kindOfValue, double[] values, double max, double scale) {

        String name = kindOfValue.substring(0,1).toUpperCase() + kindOfValue.substring(1);
        return name + "=" + String.format("%.3f", recordsHandler.calculateRMS(values, max, scale));
    }

    public Object[][] getGoogleTableCharts(double frequency) {
        int size = observersSortedByArduinoPins.size();

        Object[][] table = (size < 2) ? new Object[2][1] : new Object[2][size + 3];

        for (int i = 0; i < observersSortedByArduinoPins.size(); i++) {
            MeasuringVariableType type = observersSortedByArduinoPins.get(i).getMeasuringVariableType();
            table[0][i] = type.getVariable().toUpperCase() + type.getPhase();
            table[1][i] = String.format("%.3f", recordsHandler.calculateRMS(i));
        }

        if (size < 2) {
            return table;
        }
        HashMap<String, Double> powerAndShiftAngle = recordsHandler
                .calculatePowerAndShiftAngle(frequency, 0, 1);
        table[0][size] = "P, Вт";
        table[1][size] = powerAndShiftAngle.get("power");
        table[0][size+1] = "P1, Вт";
        table[1][size+1] = powerAndShiftAngle.get("power1");
        table[0][size+2] = "φ, град";
        table[1][size + 2] = powerAndShiftAngle.get("shiftAngle");

        return table;
    }

    private int compareObserverEntities(ObserverEntity o1, ObserverEntity o2) {
        long l1 = communicator.getCommandNumber((byte) 1, List.of(o1.getArduinoPins()));
        long l2 = communicator.getCommandNumber((byte) 1, List.of(o2.getArduinoPins()));
        return Long.compare(l2, l1);
    }

    private void requestDataAndConvertToRecords(double measurementTime) {

        int amountOfRecordsPerSensor =communicator
                .determineAndSendCommandToArduino(observersSortedByArduinoPins, measurementTime);

        RecordEntity[][] recordEntities = communicator
                .getRecords(observersSortedByArduinoPins, amountOfRecordsPerSensor);

        recordsHandler.setDataForConversion(recordEntities, observersSortedByArduinoPins);
    }

}
