package org.observer.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.observer.dto.scanning.CSVFile;
import org.observer.dto.predict.TargetSeriesData;
import org.observer.dto.scanning.ScanTime;
import org.observer.services.ScanningService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping(value = "/scanning")
@RequiredArgsConstructor
public class ScanningController {

    private final Logger logger = LogManager.getLogger(ScanningController.class);

    private final Marker historyMarker = MarkerManager.getMarker("history");

    private final ScanningService scanningService;


    @GetMapping(value = "/index.html")
    public String scanning(Model model,
                         @RequestParam(value = "id",  required = false) Integer idOfMonitoringSystemEntity) {

        logger.info(historyMarker,"GET /scanning/index.html?id=" + idOfMonitoringSystemEntity);

        if (idOfMonitoringSystemEntity != null) {
            if (!scanningService.initializeScanningService(idOfMonitoringSystemEntity)) {
                return "redirect:/index.html";
            }
        }

        attributeInit(model);
        return "/scanning/index.html";
    }

    @PostMapping("/executeScanning")
    public String executeScanning(@Valid ScanTime scanTime
            , BindingResult bindingResult, Model model) {

        logger.info(historyMarker,"Post /scanning/startScanning. {}", scanTime);

        if (bindingResult.hasErrors()) {
            attributeInit(model, scanTime);
            logger.info(historyMarker,"wrong format: {}", scanTime);
            return "/scanning/index.html";
        }

        scanningService.executeScanning(scanTime);

        return "redirect:/scanning/index.html";
    }


    @PostMapping("/writeToCSVFile")
    public String writeToCSVFile(@Valid CSVFile csvFile
            , BindingResult bindingResult, Model model) {

        logger.info(historyMarker,"Post /scanning/writeToCSVFile. {}", csvFile);

        if (bindingResult.hasErrors()) {
            attributeInit(model, csvFile);

            logger.info(historyMarker,"wrong format: {}", csvFile);
            return "/scanning/index.html";
        }

        scanningService.writeToCSVFile(csvFile);

        return "redirect:/scanning/index.html";
    }

    private void attributeInit(Model model) {
        model.addAttribute("response", scanningService.getScanningResponse());
        model.addAttribute("scanTime", new ScanTime());
        model.addAttribute("csvFile", scanningService.getCSVFile());
    }

    private void attributeInit(Model model, Object object) {
        model.addAttribute("response", scanningService.getScanningResponse());

        if (!object.getClass().equals(ScanTime.class)) {
            model.addAttribute("scanTime", new ScanTime());
        }

        if (!object.getClass().equals(CSVFile.class)) {
            model.addAttribute("csvFile", scanningService.getCSVFile());
        }

        if (!object.getClass().equals(TargetSeriesData.class)) {
            model.addAttribute("frequencyAndLevelOfLoad", new TargetSeriesData());
        }

    }
}
