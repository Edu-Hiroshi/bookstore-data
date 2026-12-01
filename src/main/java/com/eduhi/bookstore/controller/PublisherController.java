package com.eduhi.bookstore.controller;

import com.eduhi.bookstore.dto.PublisherDto;
import com.eduhi.bookstore.dto.PublisherRecordDto;
import com.eduhi.bookstore.exception.NotFoundException;
import com.eduhi.bookstore.services.PublisherService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/bookstore/publishers")
public class PublisherController {

    private final PublisherService publisherService;

    public PublisherController(PublisherService publisherService) {
        this.publisherService = publisherService;
    }

    @PostMapping
    public ResponseEntity<PublisherDto> savePublisher (@RequestBody @Valid PublisherRecordDto publisherRecordDto) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(PublisherDto.from(publisherService.savePublisher(publisherRecordDto)));
    }

    @GetMapping
    public ResponseEntity<List<PublisherDto>> getAllPublishers() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(publisherService.getAllPublishers().stream()
                        .map(PublisherDto::from)
                        .toList());
    }

    @GetMapping("/")
    public ResponseEntity<PublisherDto> getPublisherById(@RequestParam(value = "publisher-id") UUID id)
            throws NotFoundException {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(PublisherDto.from(publisherService.getPublisherById(id)));
    }

    @PutMapping(value = "/{id}")
    public ResponseEntity<PublisherDto> updatePublisher(@PathVariable(value = "id") UUID id,
                                                        @RequestBody @Valid PublisherRecordDto publisherRecordDto)
            throws NotFoundException {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(PublisherDto.from(publisherService.updatePublisher(
                        id,
                        publisherRecordDto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePublisher(@PathVariable UUID id) {
        publisherService.deletePublisher(id);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body("Publisher deleted successfully.");
    }
}
