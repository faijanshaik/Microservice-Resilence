package org.example.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "student-service", url = "http://localhost:8080")
public interface StudentClient {
    @GetMapping("/student/getAllStudents")
    public String getAllStudents();
}
