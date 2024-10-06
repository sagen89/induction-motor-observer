package org.observer.dto;

import lombok.Data;

import java.util.List;

@Data
public class ReceptionResponse {

    private int portIsOpen;

    private boolean serialPortIsInvalid;

    private List<String> namesPort;

    private Object[][] tableOfDiagnosableElectricalMachinesTable;

}
