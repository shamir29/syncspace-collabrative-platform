export interface User { id:number; fullName:string; email:string; avatarUrl?:string }
export interface AuthData { accessToken:string; tokenType:string; user:User }
export interface ApiResponse<T> { success:boolean; message:string; data:T }
export interface Workspace { id:number; name:string; description?:string; ownerId:number; createdAt:string }
export interface Card { id:number; title:string; description?:string; status:'BACKLOG'|'TO_DO'|'IN_PROGRESS'|'IN_REVIEW'|'DONE'; priority:'LOW'|'MEDIUM'|'HIGH'|'CRITICAL'; assigneeId?:number|null; assigneeName?:string; position:number; version:number; dueDate?:string|null }
export interface ChatMessage { id:number; senderId:number; senderName:string; senderAvatar?:string; message:string; createdAt:string; editedAt?:string; deletedAt?:string; replyToId?:number }
