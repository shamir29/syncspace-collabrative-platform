package com.syncspace.service;
import com.syncspace.entity.*;
import com.syncspace.exception.ApiException;
import com.syncspace.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*;
import java.util.*;

@Service
public class AttachmentService {
 private final BoardCardRepository cards;
 private final CardAttachmentRepository attachments;
 private final WorkspaceService workspaces;
 private final Path root;
  private static final Set<String> ALLOWED=Set.of(
  "image/png","image/jpeg","image/gif","application/pdf","text/plain",
  "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
  "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
  "application/zip"
  );

 public AttachmentService(BoardCardRepository cards,CardAttachmentRepository attachments,WorkspaceService workspaces,@Value("${app.attachments-dir:./storage/attachments}") String attachmentsDir){
  this.cards=cards;this.attachments=attachments;this.workspaces=workspaces;
  this.root=Paths.get(attachmentsDir).toAbsolutePath().normalize();
 }

 @Transactional
 public CardAttachment upload(User user,Long cardId,MultipartFile file){
  BoardCard card=cards.findById(cardId).orElseThrow(()->new ApiException(404,"Card not found"));
  workspaces.requireMember(card.getWorkspace(),user);
  if(file.isEmpty())throw new ApiException(400,"Attachment cannot be empty");
  if(file.getSize()>10*1024*1024)throw new ApiException(400,"Attachment exceeds the 10 MB limit");
  String contentType=file.getContentType()==null?"application/octet-stream":file.getContentType();
  if(!ALLOWED.contains(contentType))throw new ApiException(415,"File type is not allowed");
  try{
   Files.createDirectories(root);
   String safeName=UUID.randomUUID()+"-"+Paths.get(file.getOriginalFilename()==null?"upload":file.getOriginalFilename()).getFileName();
   Path target=root.resolve(safeName).normalize();
   Files.copy(file.getInputStream(),target,StandardCopyOption.REPLACE_EXISTING);
   CardAttachment attachment=new CardAttachment();
   attachment.setCard(card);attachment.setUploadedBy(user);attachment.setFileName(file.getOriginalFilename());
   attachment.setStorageKey(target.toString());attachment.setContentType(contentType);attachment.setFileSize(file.getSize());
   return attachments.save(attachment);
  }catch(Exception e){throw new ApiException(500,"Attachment could not be stored");}
 }

 public List<CardAttachment> list(User user,Long cardId){
  BoardCard card=cards.findById(cardId).orElseThrow(()->new ApiException(404,"Card not found"));
  workspaces.requireMember(card.getWorkspace(),user);return attachments.findByCardIdOrderByCreatedAtDesc(cardId);
 }

 public byte[] download(User user,Long attachmentId){
  CardAttachment attachment=attachments.findById(attachmentId).orElseThrow(()->new ApiException(404,"Attachment not found"));
  workspaces.requireMember(attachment.getCard().getWorkspace(),user);
  try{return Files.readAllBytes(Paths.get(attachment.getStorageKey()));}catch(Exception e){throw new ApiException(404,"Attachment file not found");}
 }

 @Transactional
 public void delete(User user,Long attachmentId){
  CardAttachment attachment=attachments.findById(attachmentId).orElseThrow(()->new ApiException(404,"Attachment not found"));
  workspaces.requireMember(attachment.getCard().getWorkspace(),user);
  if(!attachment.getUploadedBy().getId().equals(user.getId()))throw new ApiException(403,"Only the uploader can delete this attachment");
  try{Files.deleteIfExists(Paths.get(attachment.getStorageKey()));}catch(Exception e){throw new ApiException(500,"Attachment file could not be removed");}
  attachments.delete(attachment);
 }
}
