package org.observer.controllers;

import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.observer.services.DetectionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping(value = "/detection")
@RequiredArgsConstructor
public class DetectionController {

    private final Logger logger = LogManager.getLogger(DetectionController.class);

    private final Marker historyMarker = MarkerManager.getMarker("history");

    private final DetectionService detectionService;

    @GetMapping(value = "/index.html")
    public String detection(Model model,
                          @RequestParam(value = "id",  required = false) Integer idOfMonitoringSystemEntity,
                          @RequestParam(value = "baseUrl",  required = false) String baseUrl) {

        logger.info(historyMarker,"GET /detection/index.html?id="
                +idOfMonitoringSystemEntity+"&baseUrl=" + baseUrl);

        if (idOfMonitoringSystemEntity != null) {
            if (!detectionService.initializeDetectionServices(idOfMonitoringSystemEntity, baseUrl)){
                return "redirect:/index.html";
            }
            return "redirect:/detection/index.html";
        }

        model.addAttribute("response", detectionService.getResponse());

        return "/detection/index.html";
    }

}
