package org.example.controller;

import org.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
/*
   In microservices services commonly communicates with each other using REST over HTTP, and spring provides multiple clients
   for this communication
   1.Rest Template - depricated and block ( other request must wait for the response for the first request)
     some commom methods of Rest Template
     -------------------------------------
     1.getForObject() --> sends only GET http request and only returns response body, it cannot returns headers,body,http status
     2.getForEntity() --> send only GTE http request and returns responseEntity ,like headers,body and http status
     3.exchange() --> it can handle any type of HTTP request like GET,POST,PUT..., and it is most flexible, it allows ccustom headers
                     requestbody and ful response
     4.delete() --> it sends the delete request and returns void
   2.Feign Client - it is developed by netflix and today it was provided by spring cloud you can use feign client by
                    adding spring cloud starter openfeign dependency into pom.xml and you can enable it by declaring
                    @EnableFeignClients
   3.Web Client - it is also a way to communicate between the servers , it is usefull where you want to work with multiple
                  requests concurrently without waiting for the response ,and netty is used here to map the repsonse with the
                  correct request which is waiting for the response

 */
@RestController
@RequestMapping("/user")
public class controller {

    @Autowired
    UserService service;


    @GetMapping("/fetchUsers")
    public String fetchUsers(){
        return "RestTemplate :" + service.getUserDetail();
    }

    @GetMapping("/getUsers")
    public String getUsers(){
        return "Feign Client :" + service.getUserDetails();
    }

    @GetMapping("/users")
    public String users(){

        return "Web Client :" + service.getUsersInfo().block();
    }
}
