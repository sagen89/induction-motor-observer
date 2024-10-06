package org.observer.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.observer.config.SystemPort;
import org.observer.dto.NumberOfEntityInTable;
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

    private void attributeInit(Model model) {
        model.addAttribute("response", receptionService.getResponse());
        model.addAttribute("systemPort", receptionService.getSystemPort());
        model.addAttribute("numberOfEntityInTable", new NumberOfEntityInTable());
    }

    private void attributeInit(Model model, Object object) {
        model.addAttribute("response", receptionService.getResponse());
        model.addAttribute("systemPort", receptionService.getSystemPort());

        if (!object.getClass().equals(NumberOfEntityInTable.class)) {
            model.addAttribute("numberOfEntityInTable", new NumberOfEntityInTable());
        }

    }

}
