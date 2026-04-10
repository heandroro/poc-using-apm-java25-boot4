package br.com.suaempresa.grafica.adapter.in.web;

import java.time.OffsetDateTime;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system")
public class SystemController {

    @GetMapping("/ping")
    SystemStatusResponse ping() {
        return new SystemStatusResponse("ok", OffsetDateTime.now());
    }

    record SystemStatusResponse(String status, OffsetDateTime timestamp) {
    }
}