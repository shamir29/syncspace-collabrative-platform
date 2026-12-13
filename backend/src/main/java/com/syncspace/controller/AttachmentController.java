package com.syncspace.controller;
import com.syncspace.dto.ApiResponse;
import com.syncspace.entity.CardAttachment;
import com.syncspace.entity.User;
import com.syncspace.service.AttachmentService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class AttachmentController {
 private final AttachmentService service;
 public AttachmentController(AttachmentService service){this.service=service;}

 @PostMapping(value="/cards/{cardId}/attachments",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
 public ApiResponse<Map<String,Object>> upload(@AuthenticationPrincipal User u,@PathVariable Long cardId,@RequestParam("file") MultipartFile file){
  CardAttachment a=service.upload(u,cardId,file);
  return ApiResponse.ok("Attachment uploaded",Map.of("id",a.getId(),"fileName",a.getFileName(),"contentType",a.getContentType(),"fileSize",a.getFileSize(),"createdAt",a.getCreatedAt()));
 }

 @GetMapping("/cards/{cardId}/attachments")
 public ApiResponse<List<Map<String,Object>>> list(@AuthenticationPrincipal User u,@PathVariable Long cardId){
  List<Map<String,Object>> result=service.list(u,cardId).stream().map(a->Map.<String,Object>of("id",a.getId(),"fileName",a.getFileName(),"contentType",a.getContentType()==null?"application/octet-stream":a.getContentType(),"fileSize",a.getFileSize()==null?0:a.getFileSize(),"createdAt",a.getCreatedAt())).toList();
  return ApiResponse.ok(result);
 }

 @GetMapping("/attachments/{attachmentId}")
 public ResponseEntity<ByteArrayResource> download(@AuthenticationPrincipal User u,@PathVariable Long attachmentId){
  byte[] bytes=service.download(u,attachmentId);
  return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment").contentLength(bytes.length).body(new ByteArrayResource(bytes));
 }

 @DeleteMapping("/attachments/{attachmentId}")
 public ApiResponse<Void> delete(@AuthenticationPrincipal User u,@PathVariable Long attachmentId){service.delete(u,attachmentId);return ApiResponse.ok("Attachment deleted",null);}
}
