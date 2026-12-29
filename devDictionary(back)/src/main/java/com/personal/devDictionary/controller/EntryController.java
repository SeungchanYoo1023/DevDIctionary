package com.personal.devDictionary.controller;

import com.personal.devDictionary.service.EntryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class EntryController {
    private final EntryService entryService;

    
}
