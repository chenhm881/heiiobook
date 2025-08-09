package com.chm.book.article.controller;

import org.springframework.web.bind.annotation.*;


import java.io.InputStream;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.IntStream;

@RestController
@RequestMapping("/api")
public class InfoController {


    @CrossOrigin
    @RequestMapping("hello")
    public String helloWorld() {
        int a = 5/0;
        return "Hello World";
    }

    @RequestMapping("find")
    public String getBlog()
    {

        return "hello article";
    }


}
