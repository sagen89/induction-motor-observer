package org.observer.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.observer.dto.measuring.FreqForMeasuring;
import org.observer.dto.scanning.CSVFile;
import org.observer.dto.scanning.ScanTime;
import org.observer.services.MeasuringService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping(value = "/measuring")
@RequiredArgsConstructor
public class MeasuringController {

    private final Logger logger = LogManager.getLogger(MeasuringController.class);

    private final Marker historyMarker = MarkerManager.getMarker("history");

    private final MeasuringService measuringService;


    @GetMapping(value = "/index.html")
    public String measuring(Model model,
                           @RequestParam(value = "id",  required = false) Integer idOfMonitoringSystemEntity) {

        logger.info(historyMarker,"GET /measuring/index.html?id=" + idOfMonitoringSystemEntity);

        if (idOfMonitoringSystemEntity != null) {
            if (!measuringService.initializeMeasuringService(idOfMonitoringSystemEntity)) {
                return "redirect:/index.html";
            }
        }

        attributeInit(model);
        return "/measuring/index.html";
    }

    @PostMapping("/executeMeasuring")
    public String executeMeasuring(@Valid FreqForMeasuring frequency
            , BindingResult bindingResult, Model model) {

        logger.info(historyMarker,"Post /measuring/startMeasuring. {}", frequency);

        if (bindingResult.hasErrors()) {
            attributeInit(model, frequency);
            logger.info(historyMarker,"wrong format: {}", frequency);
            return "/measuring/index.html";
        }

        ScanTime scanTime = new ScanTime();
        scanTime.setScanTime(3.0/frequency.getFrequency()*1000);

        measuringService.executeMeasuring(frequency.getFrequency(), scanTime);

        return "redirect:/measuring/index.html";
    }


    @PostMapping("/writeToCSVFile")
    public String writeToCSVFile(@Valid CSVFile csvFile
            , BindingResult bindingResult, Model model) {

        logger.info(historyMarker,"Post /scanning/writeToCSVFile. {}", csvFile);

        if (bindingResult.hasErrors()) {
            attributeInit(model, csvFile);

            logger.info(historyMarker,"wrong format: {}", csvFile);
            return "/measuring/index.html";
        }

        measuringService.writeToCSVFile(csvFile);

        return "redirect:/measuring/index.html";
    }

    private void attributeInit(Model model) {
        model.addAttribute("response", measuringService.getMeasuringResponse());
        model.addAttribute("frequency", new FreqForMeasuring());
        model.addAttribute("csvFile", measuringService.getCSVFile());
    }

    private void attributeInit(Model model, Object object) {
        model.addAttribute("response", measuringService.getMeasuringResponse());

        if (!object.getClass().equals(FreqForMeasuring.class)) {
            model.addAttribute("frequency", new FreqForMeasuring());
        }

        if (!object.getClass().equals(CSVFile.class)) {
            model.addAttribute("csvFile", measuringService.getCSVFile());
        }


    }


}
