package com.syncspace.controller;
import com.syncspace.dto.ApiResponse;
import com.syncspace.entity.User;
import com.syncspace.service.AiService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/v1/workspaces")
public class AiController {
 private final AiService ai;
 public AiController(AiService ai){this.ai=ai;}
 @PostMapping("/{id}/ai/summary") public ApiResponse<Map<String,Object>> summary(@AuthenticationPrincipal User u,@PathVariable Long id){return ApiResponse.ok(ai.summary(u,id,"Workspace summary"));}
 @PostMapping("/{id}/ai/action-items") public ApiResponse<Map<String,Object>> actions(@AuthenticationPrincipal User u,@PathVariable Long id){return ApiResponse.ok(ai.summary(u,id,"Extract action items"));}
 @PostMapping("/{id}/ai/questions") public ApiResponse<Map<String,Object>> questions(@AuthenticationPrincipal User u,@PathVariable Long id){return ApiResponse.ok(ai.summary(u,id,"Suggest discussion questions"));}
 @PostMapping("/{id}/ai/task-suggestions") public ApiResponse<Map<String,Object>> tasks(@AuthenticationPrincipal User u,@PathVariable Long id){return ApiResponse.ok(ai.summary(u,id,"Suggest potential tasks; do not claim they were saved"));}
}
