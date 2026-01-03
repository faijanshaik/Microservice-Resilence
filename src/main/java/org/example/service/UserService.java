package org.example.service;


import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.netty.util.Timeout;
import org.example.Main;
import org.example.client.StudentClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import reactor.core.publisher.Mono;

import java.util.concurrent.TimeoutException;

@Service
public class UserService {

    @Autowired
    RestTemplate restTemplate;
    @Autowired
    WebClient webClient;
    @Autowired
    StudentClient studentClient;

    @Retry(name = "studentService", fallbackMethod = "fallBackUser")
    @CircuitBreaker(name = "studentService", fallbackMethod = "fallBackUser")
    public String getUserDetail(){
        String url = "http://localhost:8080/student/getAllStudents";
        String result = restTemplate.getForObject(url,String.class);
        return result;
    }

    @Retry(name = "studentService", fallbackMethod = "fallbackGetUserInfo")
    @CircuitBreaker(name ="studentService" , fallbackMethod = "fallbackGetUserInfo")
    public Mono<String> getUsersInfo(){
        return webClient.get()
                .uri("http://localhost:8080/student/getAllStudents")
                .retrieve()
                .bodyToMono(String.class);
    }

    @Retry(name = "studentService", fallbackMethod = "fallBackUser")
    @CircuitBreaker(name = "studentService", fallbackMethod = "fallBackUser")
    public String getUserDetails(){

        return studentClient.getAllStudents();
    }

    public Mono<String> fallbackGetUserInfo(Throwable t) {
        if(t instanceof WebClientRequestException){
            return Mono.just("Student service is down (connection is refused)");
        }
        if(t instanceof TimeoutException){
            return Mono.just("Student service is slow. please retry");
        }
        return Mono.just("Student service is down, please try later");
    }

    public String fallBackUser(Throwable ex){
        if(ex instanceof ResourceAccessException){
            return "Student service is down (connection is refused)";
        }
        if(ex instanceof TimeoutException){
            return "Student service is slow. please retry";
        }

        return "Student service is down, please try later";
    }
}
