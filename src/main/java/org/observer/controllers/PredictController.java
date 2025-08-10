package org.observer.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.observer.dto.predict.TargetSeriesData;
import org.observer.dto.predict.PredictTime;
import org.observer.services.PredictServices;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping(value = "/predict")
@RequiredArgsConstructor
public class PredictController {

    private final Logger logger = LogManager.getLogger(PredictController.class);

    private final Marker historyMarker = MarkerManager.getMarker("history");

    private final PredictServices predictServices;

    @GetMapping(value = "/index.html")
    public String predict(Model model,
                           @RequestParam(value = "id",  required = false) Integer idOfMonitoringSystemEntity,
                          @RequestParam(value = "baseUrl",  required = false) String baseUrl) {

        logger.info(historyMarker,"GET /predict/index.html?id="
                +idOfMonitoringSystemEntity+"&baseUrl=" + baseUrl);

        if (idOfMonitoringSystemEntity != null) {
            if (!predictServices.initializePredictServices(idOfMonitoringSystemEntity, baseUrl)){
                return "redirect:/index.html";
            }
        }

        attributeInit(model);
        return "/predict/index.html";
    }

    @PostMapping("/executePrediction")
    public String executePrediction(@Valid PredictTime predictTime
            , BindingResult bindingResult, Model model) {

        logger.info(historyMarker,"Post /predict/executePrediction. {}", predictTime);

        if (bindingResult.hasErrors()) {
            attributeInit(model, predictTime);
            logger.info(historyMarker,"wrong format: {}", predictTime);
            return "/predict/index.html";
        }

        predictServices.executePrediction(predictTime);

        return "redirect:/predict/index.html";
    }

    @PostMapping("/stackSeriesData")
    public String stackSeriesData(@Valid TargetSeriesData targetSeriesData
            , BindingResult bindingResult, Model model) {

        logger.info(historyMarker,"Post /predict/stackSeriesData. {}", targetSeriesData);

        if (bindingResult.hasErrors()) {
            attributeInit(model, targetSeriesData);
            logger.info(historyMarker,"wrong format: {}", targetSeriesData);
            return "/predict/index.html";
        }

        predictServices.stackSeriesData(targetSeriesData);

        return "redirect:/predict/index.html";
    }

    private void attributeInit(Model model) {
        model.addAttribute("response", predictServices.getPredictResponse());
        model.addAttribute("predictTime", new PredictTime());
        model.addAttribute("targetSeriesData", new TargetSeriesData());
    }

    private void attributeInit(Model model, Object object) {
        model.addAttribute("response", predictServices.getPredictResponse());

        if (!object.getClass().equals(PredictTime.class)) {
            model.addAttribute("predictTime", new PredictTime());
        }

        if (!object.getClass().equals(TargetSeriesData.class)) {
            model.addAttribute("targetSeriesData", new TargetSeriesData());
        }
    }

}
