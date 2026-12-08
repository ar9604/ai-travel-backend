package com.example.traveljava.controller;

import com.example.traveljava.dto.ChatRequestDTO;
import com.example.traveljava.dto.TravelResquestDTO;
import com.example.traveljava.service.TravelService;
import com.example.traveljava.vo.Result;
import com.example.traveljava.vo.TravelRecommendVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/travel")
@RequiredArgsConstructor
public class TravelController {

    private final TravelService travelService;

    @GetMapping("/hello")
    public Result<String> hello(){
        return Result.ok("hello world");
    }

    @PostMapping("/recommend")
    public Result<TravelRecommendVO> recommend(@Valid @RequestBody TravelResquestDTO travelResquestDTO){
        System.out.println(travelResquestDTO.getCity());
        System.out.println(travelResquestDTO.getDays());
        System.out.println(travelResquestDTO.getTotalBudget());
        TravelRecommendVO travelRecommendVO = travelService.recommend(travelResquestDTO.getCity(), travelResquestDTO.getDays(), travelResquestDTO.getTotalBudget());
        return Result.ok(travelRecommendVO);
    }

    @PostMapping(value = "/chat",produces = "text/plain-streamed")//produces指定返回流式数据
    public SseEmitter chat(@Valid @RequestBody ChatRequestDTO chatRequestDTO){
        return travelService.chat(chatRequestDTO.getMessage());
    }



}
