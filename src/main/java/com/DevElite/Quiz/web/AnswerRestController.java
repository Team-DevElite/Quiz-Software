
package com.DevElite.Quiz.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.DevElite.Quiz.service.AnswerService;
import com.DevElite.Quiz.web.dto.AnswerResponseDto;
import com.DevElite.Quiz.web.dto.CreateAnswerDto;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/answers")
@CrossOrigin(origins = "*")
public class AnswerRestController {

    private final AnswerService answerService;

    public AnswerRestController(AnswerService answerService) {
        this.answerService = answerService;
    }

    @PostMapping
    public ResponseEntity<AnswerResponseDto> submitAnswer(
            @Valid @RequestBody CreateAnswerDto request) {

        AnswerResponseDto response =
                answerService.submitAnswer(request.answerOptionId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
