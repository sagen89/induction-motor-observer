package org.observer.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.observer.config.SystemPort;
import org.observer.dto.NumberOfEntityInTable;
import org.observer.dto.predict.BaseUrlForPredict;
import org.observer.services.Predictor;
import org.observer.services.ReceptionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class DefaultController {

    private final Logger logger = LogManager.getLogger(DefaultController.class);
    private final Marker historyMarker = MarkerManager.getMarker("history");

    private final ReceptionService receptionService;

    private final Predictor predictor;

    @GetMapping(value = {"/reception/main", "/index.html"})
    public String reception(Model model) {

        logger.info(historyMarker,"GET /reception/main return index.html");

        attributeInit(model);

        return "/index.html";
    }

    @PostMapping("/reception/openSerialPort")
    public String openSerialPort(SystemPort systemPort) {

        logger.info(historyMarker,"Post /reception/openSerialPort. {}", systemPort);

        receptionService.openSerialPort(systemPort);

        return "redirect:/index.html";
    }

    @PostMapping("/reception/closeSerialPort")
    public String closeSerialPort(Model model) {

        logger.info(historyMarker,"Post /reception/closeSerialPort");

        receptionService.closeSerialPort();

        return "redirect:/index.html";
    }

    @PostMapping("/reception/blink")
    public String blink(Model model) {

        logger.info(historyMarker,"Post /reception/blink");

        receptionService.blink();

        return "redirect:/index.html";
    }

    @PostMapping("/reception/scanning")
    public String scanning(@Valid NumberOfEntityInTable numberOfEntityInTable
            , BindingResult bindingResult, Model model) {

        logger.info(historyMarker,"Post /reception/scanning. {}", numberOfEntityInTable.getNumber());

        if (bindingResult.hasErrors()) {
            attributeInit(model, numberOfEntityInTable);
            logger.info(historyMarker,"wrong format: {}", numberOfEntityInTable);
            return "/index.html";
        }

        int id = receptionService.getIdByNumberOfEntityInTable(numberOfEntityInTable.getNumber());

        if (id == -1) {
            attributeInit(model, numberOfEntityInTable);
            logger.info(historyMarker,"wrong number: {}", numberOfEntityInTable);
            return "/index.html";
        } else {
            logger.info(historyMarker,"redirect:/scanning/index.html?&id={}", String.valueOf(id));
            return "redirect:/scanning/index.html?&id=".concat(String.valueOf(id));
        }
    }

    @PostMapping("/reception/measuring")
    public String measuring(@Valid NumberOfEntityInTable numberOfEntityInTable
            , BindingResult bindingResult, Model model) {

        logger.info(historyMarker,"Post /reception/measuring. {}", numberOfEntityInTable.getNumber());

        if (bindingResult.hasErrors()) {
            attributeInit(model, numberOfEntityInTable);
            logger.info(historyMarker,"wrong format: {}", numberOfEntityInTable);
            return "/index.html";
        }

        int id = receptionService.getIdByNumberOfEntityInTable(numberOfEntityInTable.getNumber());

        if (id == -1) {
            attributeInit(model, numberOfEntityInTable);
            logger.info(historyMarker,"wrong number: {}", numberOfEntityInTable);
            return "/index.html";
        } else {
            logger.info(historyMarker,"redirect:/measuring/index.html?&id={}", String.valueOf(id));
            return "redirect:/measuring/index.html?&id=".concat(String.valueOf(id));
        }
    }

    @PostMapping("/reception/predict")
    public String predict(@Valid BaseUrlForPredict baseUrlForPredict
            , BindingResult bindingResult, Model model) {

        logger.info(historyMarker,"Post /reception/predict. {}", baseUrlForPredict);

        if (bindingResult.hasErrors()) {
            attributeInit(model, baseUrlForPredict);
            logger.info(historyMarker,"wrong format: {}", baseUrlForPredict);
            return "/index.html";
        }

        int id = receptionService
                .getIdByNumberOfEntityInTable(baseUrlForPredict.getNumberOfEntityInTable());


        String url = "/predict/index.html?id=".concat(String.valueOf(id));

        if (!baseUrlForPredict.getBaseUrl().isBlank()) {
            url += "&baseUrl=".concat(baseUrlForPredict.getBaseUrl());
        }

        return "redirect:".concat(url);
    }

    @PostMapping("/reception/detection")
    public String detection(@Valid BaseUrlForPredict baseUrlForPredict
            , BindingResult bindingResult, Model model) {

        logger.info(historyMarker,"Post /reception/detection. {}", baseUrlForPredict);

        if (bindingResult.hasErrors()) {
            attributeInit(model, baseUrlForPredict);
            logger.info(historyMarker,"wrong format: {}", baseUrlForPredict);
            return "/index.html";
        }

        int id = receptionService
                .getIdByNumberOfEntityInTable(baseUrlForPredict.getNumberOfEntityInTable());


        String url = "/detection/index.html?id=".concat(String.valueOf(id));

        if (!baseUrlForPredict.getBaseUrl().isBlank()) {
            url += "&baseUrl=".concat(baseUrlForPredict.getBaseUrl());
        }
//        WebClient client = WebClient.create("https://f55b-34-48-151-3.ngrok-free.app");

//        ConnectionResponse connectionResponse = client.get().uri("/predict")
//                .retrieve().bodyToMono(ConnectionResponse.class).block();

//        System.out.println("get: " + connectionResponse);
//        {"col_1": [3, 2, 1, 0], "col_2": ["a", "b", "c", "d"]}
//        DetectionRequestBody detectionRequestBody = new DetectionRequestBody();
//        detectionRequestBody.setTime(List.of(3.0, 2.0, 1.0, 0.0));
//        detectionRequestBody.setCol1(List.of("a", "b", "c", "d"));
//        System.out.println("body: " + detectionRequestBody);
//        DetectionResponse detectionResponse = client.post().uri("/predict").contentType(MediaType.APPLICATION_JSON)
//                .bodyValue(detectionRequestBody).retrieve().bodyToMono(DetectionResponse.class).block();
//
//        System.out.println("post: " + detectionResponse);

        return "redirect:".concat(url);
//        return "redirect:/detection/index.html?&id=".concat(String.valueOf(id));
    }

    private void attributeInit(Model model) {
        model.addAttribute("response", receptionService.getResponse());
        model.addAttribute("systemPort", receptionService.getSystemPort());
        model.addAttribute("numberOfEntityInTable", new NumberOfEntityInTable());
        model.addAttribute("baseUrlForPredict", new BaseUrlForPredict());
    }

    private void attributeInit(Model model, Object object) {
        model.addAttribute("response", receptionService.getResponse());
        model.addAttribute("systemPort", receptionService.getSystemPort());

        if (!object.getClass().equals(NumberOfEntityInTable.class)) {
            model.addAttribute("numberOfEntityInTable", new NumberOfEntityInTable());
        }

//        if (!object.getClass().equals(BaseUrlForPredict.class)) {
//            model.addAttribute("baseUrlForDPredict", new BaseUrlForPredict());
//        }
    }

}
