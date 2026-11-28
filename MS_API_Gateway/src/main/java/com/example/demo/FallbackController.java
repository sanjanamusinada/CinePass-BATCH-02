package com.example.demo;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
@CrossOrigin(origins = "*")
@RestController
public class FallbackController {
  @GetMapping("fallback/ms1")
  public String ms1Fallback() {
    return "<body bgcolor='#FF0000'>\r\n"
        + "            <div class=\"box\">\r\n"
        + "                <h1>⚠️ MS1 Service is Down</h1>\r\n"
        + "                <p>Please try again later.</p>\r\n"
        + "                <p>🔄 Circuit Breaker Fallback Activated</p>\r\n"
        + "            </div>\r\n"
        + "        </body>";
  }
}