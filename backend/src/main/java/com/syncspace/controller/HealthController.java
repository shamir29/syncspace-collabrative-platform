package com.syncspace.controller;
import com.syncspace.dto.ApiResponse;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/v1")
public class HealthController {
 @GetMapping("/health") public ApiResponse<Map<String,String>> health(){return ApiResponse.ok(Map.of("status","UP"));}
}
