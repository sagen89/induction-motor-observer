package services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.observer.model.ObserverEntity;
import org.observer.model.RecordEntity;
import org.observer.services.RecordsHandler;

import java.util.Set;

public class RecordHandlerTest {

    RecordsHandler recordsHandler;

    Set<ObserverEntity> observerEntitySet;

    RecordEntity[] records;

    @BeforeEach
    void beforeEach() {
        recordsHandler = new RecordsHandler();



    }


    RecordEntity[] getRecords() {
        int size = 20;
        double w = 2 * Math.PI * 50;
        records = new RecordEntity[size];

//        for ( int i = 0; i < size; i++) {
//            RecordEntity recordEntity = new RecordEntity();
//            recordEntity.setTimeSpan(i/1_000 * 1_000_000);
//            recordEntity.setValue((int)(Math.sin(w * i/1_000) * 1000) + -634);
//
//
//
//
//        }


        return null;
    }


    @Test
    void recordsToChartsOfScope_test() {

    }

}
