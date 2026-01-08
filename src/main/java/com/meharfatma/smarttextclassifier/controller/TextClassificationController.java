package com.meharfatma.smarttextclassifier.controller;

import com.meharfatma.smarttextclassifier.dto.TextRequest;
import com.meharfatma.smarttextclassifier.dto.TextResponse;
import com.meharfatma.smarttextclassifier.service.TextClassificationService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TextClassificationController {

    private final TextClassificationService service;

    public TextClassificationController(TextClassificationService service) {
        this.service = service;
    }

    @PostMapping("/classify")
    public TextResponse classify(@RequestBody TextRequest request) {
        return service.classifyText(request.getText());
    }
}
