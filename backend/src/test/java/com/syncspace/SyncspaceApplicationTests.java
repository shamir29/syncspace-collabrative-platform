package com.syncspace;

import com.syncspace.entity.BoardCard;
import com.syncspace.entity.ChatMessage;
import com.syncspace.entity.CardAttachment;
import com.syncspace.entity.User;
import com.syncspace.entity.Workspace;
import com.syncspace.entity.WorkspaceMember;
import com.syncspace.enums.WorkspaceRole;
import com.syncspace.repository.BoardCardRepository;
import com.syncspace.repository.ActivityLogRepository;
import com.syncspace.repository.ChatMessageRepository;
import com.syncspace.repository.UserRepository;
import com.syncspace.repository.WorkspaceMemberRepository;
import com.syncspace.repository.WorkspaceRepository;
import com.syncspace.repository.CardCommentRepository;
import com.syncspace.repository.CardAttachmentRepository;
import com.syncspace.service.AttachmentService;
import com.syncspace.service.CollaborationService;
import com.syncspace.service.WorkspaceService;
import com.syncspace.service.AuthService;
import com.syncspace.service.AiService;
import com.syncspace.dto.board.BoardDtos.CommentRequest;
import com.syncspace.enums.CardPriority;
import com.syncspace.enums.CardStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import jakarta.servlet.http.Cookie;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

@SpringBootTest
@AutoConfigureMockMvc
class SyncspaceApplicationTests {
	@Autowired private TransactionTemplate transactions;
	@Autowired private UserRepository users;
	@Autowired private WorkspaceRepository workspaces;
	@Autowired private WorkspaceMemberRepository members;
	@Autowired private ChatMessageRepository messages;
	@Autowired private BoardCardRepository cards;
	@Autowired private ActivityLogRepository activity;
	@Autowired private WorkspaceService workspaceService;
	@Autowired private CollaborationService collaborationService;
	@Autowired private AuthService authService;
	@Autowired private CardCommentRepository comments;
	@Autowired private CardAttachmentRepository attachments;
	@Autowired private AttachmentService attachmentService;
	@Autowired private MockMvc mockMvc;
	@TempDir private Path tempDir;

	@Test
	void contextLoads() {
	}

	@Test
	void readServicesMapLazyAssociationsAfterRepositoryTransactionsClose() {
		Long[] ids = transactions.execute(status -> {
			User user = new User();
			user.setFullName("Lazy Loading Test");
			user.setEmail("lazy-" + System.nanoTime() + "@example.test");
			user.setPasswordHash("test-hash");
			user = users.save(user);

			Workspace workspace = new Workspace();
			workspace.setName("Lazy Loading Workspace");
			workspace.setOwner(user);
			workspace = workspaces.save(workspace);

			WorkspaceMember member = new WorkspaceMember();
			member.setWorkspace(workspace);
			member.setUser(user);
			member.setRole(WorkspaceRole.OWNER);
			members.save(member);

			BoardCard card = new BoardCard();
			card.setWorkspace(workspace);
			card.setCreatedBy(user);
			card.setAssignee(user);
			card.setTitle("Lazy Loading Task");
			cards.save(card);

			ChatMessage message = new ChatMessage();
			message.setWorkspace(workspace);
			message.setSender(user);
			message.setMessage("Lazy Loading Message");
			messages.save(message);
			return new Long[] { user.getId(), workspace.getId() };
		});

		User detachedUser = users.findById(ids[0]).orElseThrow();
		assertEquals(1, workspaceService.list(detachedUser).size());
		assertEquals(1, workspaceService.memberList(detachedUser, ids[1]).size());
		assertEquals("Lazy Loading Task", collaborationService.cards(detachedUser, ids[1]).get(0).title());
		assertEquals("Lazy Loading Message", collaborationService.chat(detachedUser, ids[1]).get(0).message());
		assertEquals(1, members.countByUserId(ids[0]));
		assertEquals(1, members.countMembersInWorkspacesOfUser(ids[0]));
		assertEquals(1, cards.dashboardTaskCounts(ids[0], java.time.Instant.now()).getAssignedTasks());
	}

	@Test
	void authenticationRegistrationAndDuplicateEmailAreHandled() {
		String email="auth-"+System.nanoTime()+"@example.test";
		com.syncspace.dto.auth.AuthDtos.RegisterRequest request=
		 new com.syncspace.dto.auth.AuthDtos.RegisterRequest("Test User",email,"password123");
		assertEquals(email,authService.register(request).user().email());
		assertThrows(com.syncspace.exception.ApiException.class,()->authService.register(request));
	}

	@Test
	void dashboardSummaryIncludesRecentActivityWithLazyAssociations() throws Exception {
		String email="dashboard-"+System.nanoTime()+"@example.test";
		String password="password123";
		var registration=authService.register(new com.syncspace.dto.auth.AuthDtos.RegisterRequest("Dashboard Owner",email,password));
		User user=users.findById(registration.user().id()).orElseThrow();
		workspaceService.create(user,new com.syncspace.dto.workspace.WorkspaceDtos.CreateRequest("Dashboard Workspace",null));
		var login=authService.login(new com.syncspace.dto.auth.AuthDtos.LoginRequest(email,password));

		mockMvc.perform(get("/api/v1/dashboard/summary").cookie(new Cookie("SYNCSPACE_TOKEN",login.accessToken())))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.data.recentActivity[0].actorName").value("Dashboard Owner"));
	}

	@Test
	void localAiFallbackIsNotMarkedAsGenerated() {
		Long[] ids=transactions.execute(status->{
			User user=new User();user.setFullName("AI Fallback Test");user.setEmail("ai-fallback-"+System.nanoTime()+"@example.test");user.setPasswordHash("test-hash");user=users.save(user);
			Workspace workspace=new Workspace();workspace.setName("Local AI Workspace");workspace.setOwner(user);workspace=workspaces.save(workspace);
			WorkspaceMember member=new WorkspaceMember();member.setWorkspace(workspace);member.setUser(user);member.setRole(WorkspaceRole.OWNER);members.save(member);
			return new Long[]{user.getId(),workspace.getId()};
		});
		Map<String,Object> result=new AiService("",workspaceService,cards,messages,activity)
			.summary(users.findById(ids[0]).orElseThrow(),ids[1],"Workspace summary");
		assertEquals(false,result.get("generated"));
		assertEquals("local",result.get("source"));
	}

	@Test
	void authenticationUsesHttpOnlyCookieAndRequiresCsrfProtection() throws Exception {
		ObjectMapper objectMapper=new ObjectMapper();
		MvcResult csrfResult=mockMvc.perform(get("/api/v1/auth/csrf")).andExpect(status().isOk()).andReturn();
		Cookie csrfCookie=csrfResult.getResponse().getCookie("XSRF-TOKEN");
		String csrfToken=objectMapper.readTree(csrfResult.getResponse().getContentAsString()).path("data").asText();
		assertNotNull(csrfCookie);
		assertFalse(csrfToken.isBlank());

		String email="cookie-auth-"+System.nanoTime()+"@example.test";
		String body="{\"fullName\":\"Cookie Auth\",\"email\":\""+email+"\",\"password\":\"password123\"}";
		mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
			.andExpect(status().isForbidden());

		MvcResult authResult=mockMvc.perform(post("/api/v1/auth/register").cookie(csrfCookie)
			.header("X-XSRF-TOKEN",csrfToken).contentType(MediaType.APPLICATION_JSON).content(body))
			.andExpect(status().isOk()).andReturn();
		Cookie authCookie=authResult.getResponse().getCookie("SYNCSPACE_TOKEN");
		assertNotNull(authCookie);
		assertTrue(authCookie.isHttpOnly());
		assertTrue(authResult.getResponse().getHeader("Set-Cookie").contains("HttpOnly"));
		assertFalse(authResult.getResponse().getContentAsString().contains("accessToken"));

		MvcResult firstWrite=mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/api/v1/notifications/read-all")
			.cookie(csrfCookie,authCookie).header("X-XSRF-TOKEN",csrfToken))
			.andExpect(status().isOk()).andReturn();
		assertTrue(firstWrite.getResponse().getHeaders("Set-Cookie").stream()
			.noneMatch(value->value.startsWith("XSRF-TOKEN=;")));
		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/api/v1/notifications/read-all")
			.cookie(csrfCookie,authCookie).header("X-XSRF-TOKEN",csrfToken)).andExpect(status().isOk());

		mockMvc.perform(get("/api/v1/auth/me").cookie(authCookie)).andExpect(status().isOk());
		mockMvc.perform(post("/api/v1/auth/logout").cookie(csrfCookie,authCookie)
			.header("X-XSRF-TOKEN",csrfToken)).andExpect(status().isOk());
	}

	@Test
	void taskSearchAndCommentEditDeletePersist() {
		Long[] ids=transactions.execute(status->{
		 User user=new User();user.setFullName("Feature Test");user.setEmail("feature-"+System.nanoTime()+"@example.test");user.setPasswordHash("test-hash");user=users.save(user);
		 Workspace workspace=new Workspace();workspace.setName("Feature Workspace");workspace.setOwner(user);workspace=workspaces.save(workspace);
		 WorkspaceMember member=new WorkspaceMember();member.setWorkspace(workspace);member.setUser(user);member.setRole(WorkspaceRole.OWNER);members.save(member);
		 BoardCard card=new BoardCard();card.setWorkspace(workspace);card.setCreatedBy(user);card.setTitle("Searchable launch task");card.setDescription("Ship the first release");card.setStatus(CardStatus.TO_DO);card.setPriority(CardPriority.HIGH);card.setPosition(1);card=cards.save(card);
		 com.syncspace.entity.CardComment comment=new com.syncspace.entity.CardComment();comment.setCard(card);comment.setUser(user);comment.setComment("Original comment");comment=comments.save(comment);
		 return new Long[]{user.getId(),workspace.getId(),card.getId(),comment.getId()};
		});
		User user=users.findById(ids[0]).orElseThrow();
		assertEquals(1,collaborationService.cards(user,ids[1],"launch",CardStatus.TO_DO,CardPriority.HIGH,null).size());
		var updated=collaborationService.updateComment(user,ids[2],ids[3],new CommentRequest("Edited comment"));
		assertEquals("Edited comment",updated.comment());
		assertEquals(updated.editedAt()!=null,true);
		collaborationService.deleteComment(user,ids[2],ids[3]);
		var deleted=collaborationService.comments(user,ids[2]).get(0);
		assertEquals("Comment deleted",deleted.comment());
		assertEquals(deleted.deletedAt()!=null,true);
	}

	@Test
	void removedMemberCannotEditOrDeleteOwnComment() {
		Long[] ids=transactions.execute(status->{
		 User user=new User();user.setFullName("Removed Comment Author");user.setEmail("removed-comment-"+System.nanoTime()+"@example.test");user.setPasswordHash("test-hash");user=users.save(user);
		 Workspace workspace=new Workspace();workspace.setName("Revoked Comment Workspace");workspace.setOwner(user);workspace=workspaces.save(workspace);
		 WorkspaceMember member=new WorkspaceMember();member.setWorkspace(workspace);member.setUser(user);member.setRole(WorkspaceRole.OWNER);members.save(member);
		 BoardCard card=new BoardCard();card.setWorkspace(workspace);card.setCreatedBy(user);card.setTitle("Comment access check");card=cards.save(card);
		 com.syncspace.entity.CardComment comment=new com.syncspace.entity.CardComment();comment.setCard(card);comment.setUser(user);comment.setComment("Original");comment=comments.save(comment);
		 return new Long[]{user.getId(),workspace.getId(),card.getId(),comment.getId()};
		});
		User user=users.findById(ids[0]).orElseThrow();
		WorkspaceMember membership=members.findByWorkspaceIdAndUserId(ids[1],ids[0]).orElseThrow();
		members.delete(membership);
		members.flush();
		assertThrows(com.syncspace.exception.ApiException.class,()->collaborationService.updateComment(user,ids[2],ids[3],new CommentRequest("Unauthorized edit")));
		assertThrows(com.syncspace.exception.ApiException.class,()->collaborationService.deleteComment(user,ids[2],ids[3]));
	}

	@Test
	void removedMemberCannotDeleteOwnAttachment() throws Exception {
		Path storedFile=tempDir.resolve("attachment.txt");
		Files.writeString(storedFile,"attachment content");
		Long[] ids=transactions.execute(status->{
		 User user=new User();user.setFullName("Removed Attachment Uploader");user.setEmail("removed-attachment-"+System.nanoTime()+"@example.test");user.setPasswordHash("test-hash");user=users.save(user);
		 Workspace workspace=new Workspace();workspace.setName("Revoked Attachment Workspace");workspace.setOwner(user);workspace=workspaces.save(workspace);
		 WorkspaceMember member=new WorkspaceMember();member.setWorkspace(workspace);member.setUser(user);member.setRole(WorkspaceRole.OWNER);members.save(member);
		 BoardCard card=new BoardCard();card.setWorkspace(workspace);card.setCreatedBy(user);card.setTitle("Attachment access check");card=cards.save(card);
		 CardAttachment attachment=new CardAttachment();attachment.setCard(card);attachment.setUploadedBy(user);attachment.setFileName("attachment.txt");attachment.setStorageKey(storedFile.toString());attachment.setContentType("text/plain");attachment.setFileSize(19L);attachment=attachments.save(attachment);
		 return new Long[]{user.getId(),workspace.getId(),attachment.getId()};
		});
		User user=users.findById(ids[0]).orElseThrow();
		WorkspaceMember membership=members.findByWorkspaceIdAndUserId(ids[1],ids[0]).orElseThrow();
		members.delete(membership);
		members.flush();
		assertThrows(com.syncspace.exception.ApiException.class,()->attachmentService.delete(user,ids[2]));
		org.junit.jupiter.api.Assertions.assertTrue(Files.exists(storedFile));
	}

	@Test
	void workspaceAuthorizationAndInvitationFlowPersist() {
		Long[] ids=transactions.execute(status->{
		 User owner=new User();owner.setFullName("Owner");owner.setEmail("owner-"+System.nanoTime()+"@example.test");owner.setPasswordHash("test-hash");owner=users.save(owner);
		 User outsider=new User();outsider.setFullName("Outsider");outsider.setEmail("outsider-"+System.nanoTime()+"@example.test");outsider.setPasswordHash("test-hash");outsider=users.save(outsider);
		 Workspace workspace=new Workspace();workspace.setName("Authorized Workspace");workspace.setOwner(owner);workspace=workspaces.save(workspace);
		 WorkspaceMember ownerMember=new WorkspaceMember();ownerMember.setWorkspace(workspace);ownerMember.setUser(owner);ownerMember.setRole(WorkspaceRole.OWNER);members.save(ownerMember);
		 return new Long[]{owner.getId(),outsider.getId(),workspace.getId()};
		});
		User owner=users.findById(ids[0]).orElseThrow();
		User outsider=users.findById(ids[1]).orElseThrow();
		Long workspaceId=ids[2];
		assertThrows(com.syncspace.exception.ApiException.class,()->workspaceService.get(outsider,workspaceId));
		assertThrows(com.syncspace.exception.ApiException.class,()->workspaceService.memberList(outsider,workspaceId));
		String token=workspaceService.invite(owner,workspaceId,new com.syncspace.dto.workspace.WorkspaceDtos.InviteRequest(outsider.getEmail(),WorkspaceRole.MEMBER));
		var accepted=workspaceService.accept(outsider,new com.syncspace.dto.workspace.WorkspaceDtos.AcceptInvitationRequest(token));
		assertEquals(workspaceId,accepted.id());
		assertEquals(1,members.findByWorkspaceIdAndUserId(workspaceId,outsider.getId()).isPresent()?1:0);
	}
}
