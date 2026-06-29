package org.training.v2.controllers;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.PostConstruct;

@RestController
@RequestMapping("/{baseSiteId}/helper")
public class BaseController {

    private static final Logger log = LoggerFactory.getLogger(BaseController.class);

    @PostConstruct
    public void setUp(){
        log.info(">#BaseController created");
    }

    @GetMapping("/{hello}")
    public String  dummyMethod(@PathVariable("hello") final String hello)
    {
        log.info("hyrbis occ called with value: {}", hello);
        return "hybris occ response:" + hello;
    }


}
