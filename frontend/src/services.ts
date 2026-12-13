import axios from 'axios';
import {useAppStore} from './store';
import type { ApiResponse,User } from './types';
const api=axios.create({
 baseURL:import.meta.env.VITE_API_BASE_URL||(import.meta.env.DEV?'http://127.0.0.1:8080/api/v1':'/api/v1'),
 timeout:30000,
 withCredentials:true
});
let csrfToken:string|null=null;
let csrfTokenRequest:Promise<string>|null=null;
function resetCsrfToken(){csrfToken=null;csrfTokenRequest=null;}
async function getCsrfToken(){if(csrfToken)return csrfToken;if(!csrfTokenRequest){csrfTokenRequest=api.get<ApiResponse<string>>('/auth/csrf').then(r=>{csrfToken=r.data.data;return csrfToken}).finally(()=>{csrfTokenRequest=null})}return csrfTokenRequest;}
api.interceptors.request.use(async config=>{if(['post','put','patch','delete'].includes(config.method?.toLowerCase()||'')){config.headers.set('X-XSRF-TOKEN',await getCsrfToken());}return config;});
api.interceptors.response.use(r=>r,e=>{if(e.response?.status===401){resetCsrfToken();useAppStore.getState().logout();if(!window.location.pathname.startsWith('/login'))window.location.assign('/login');}return Promise.reject(e);});
export const authApi={
 register:async(fullName:string,email:string,password:string)=>{const r=await api.post<ApiResponse<User>>('/auth/register',{fullName,email,password});resetCsrfToken();return r.data;},
 login:async(email:string,password:string)=>{const r=await api.post<ApiResponse<User>>('/auth/login',{email,password});resetCsrfToken();return r.data;},
 me:()=>api.get<ApiResponse<User>>('/auth/me').then(r=>r.data),
 logout:async()=>{const r=await api.post<ApiResponse<null>>('/auth/logout');resetCsrfToken();return r.data;}
};
export const workspaceApi={list:()=>api.get<ApiResponse<any[]>>('/workspaces').then(r=>r.data),create:(name:string,description:string)=>api.post<ApiResponse<any>>('/workspaces',{name,description}).then(r=>r.data),get:(id:number)=>api.get<ApiResponse<any>>(`/workspaces/${id}`).then(r=>r.data),update:(id:number,name:string,description:string)=>api.put<ApiResponse<any>>(`/workspaces/${id}`,{name,description}).then(r=>r.data),remove:(id:number)=>api.delete<ApiResponse<null>>(`/workspaces/${id}`).then(r=>r.data),members:(id:number)=>api.get<ApiResponse<any[]>>(`/workspaces/${id}/members`).then(r=>r.data),presence:(id:number)=>api.get<ApiResponse<any[]>>(`/workspaces/${id}/presence`).then(r=>r.data),removeMember:(id:number,userId:number)=>api.delete<ApiResponse<any>>(`/workspaces/${id}/members/${userId}`).then(r=>r.data),updateMemberRole:(id:number,userId:number,role:string)=>api.patch<ApiResponse<any>>(`/workspaces/${id}/members/${userId}/role`,{role}).then(r=>r.data),invite:(id:number,email:string,role='MEMBER')=>api.post<ApiResponse<{token:string}>>(`/workspaces/${id}/invitations`,{email,role}).then(r=>r.data),accept:(token:string)=>api.post<ApiResponse<any>>('/invitations/accept',{token}).then(r=>r.data),reject:(token:string)=>api.post<ApiResponse<null>>('/invitations/reject',{token}).then(r=>r.data)};
export const boardApi={list:(id:number,filters?:{search?:string;status?:string;priority?:string;assigneeId?:number})=>{const params=new URLSearchParams();if(filters?.search)params.set('search',filters.search);if(filters?.status&&filters.status!=='ALL')params.set('status',filters.status);if(filters?.priority&&filters.priority!=='ALL')params.set('priority',filters.priority);if(filters?.assigneeId)params.set('assigneeId',String(filters.assigneeId));const suffix=params.toString()?`?${params.toString()}`:'';return api.get<ApiResponse<any[]>>(`/workspaces/${id}/cards${suffix}`).then(r=>r.data)},create:(id:number,body:any)=>api.post<ApiResponse<any>>(`/workspaces/${id}/cards`,body).then(r=>r.data),update:(id:number,cardId:number,body:any)=>api.put<ApiResponse<any>>(`/workspaces/${id}/cards/${cardId}`,body).then(r=>r.data),move:(id:number,cardId:number,body:any)=>api.patch<ApiResponse<any>>(`/workspaces/${id}/cards/${cardId}/move`,body).then(r=>r.data),remove:(id:number,cardId:number)=>api.delete<ApiResponse<null>>(`/workspaces/${id}/cards/${cardId}`).then(r=>r.data),comments:(cardId:number)=>api.get<ApiResponse<any[]>>(`/cards/${cardId}/comments`).then(r=>r.data),addComment:(cardId:number,comment:string)=>api.post<ApiResponse<any>>(`/cards/${cardId}/comments`,{comment}).then(r=>r.data),updateComment:(cardId:number,commentId:number,comment:string)=>api.patch<ApiResponse<any>>(`/cards/${cardId}/comments/${commentId}`,{comment}).then(r=>r.data),deleteComment:(cardId:number,commentId:number)=>api.delete<ApiResponse<null>>(`/cards/${cardId}/comments/${commentId}`).then(r=>r.data)};
export const chatApi={list:(id:number)=>api.get<ApiResponse<any[]>>(`/workspaces/${id}/messages`).then(r=>r.data),send:(id:number,message:string,replyToId?:number)=>api.post<ApiResponse<any>>(`/workspaces/${id}/messages`,{message,replyToId}).then(r=>r.data),update:(id:number,messageId:number,message:string)=>api.patch<ApiResponse<any>>(`/workspaces/${id}/messages/${messageId}`,{message}).then(r=>r.data),remove:(id:number,messageId:number)=>api.delete<ApiResponse<null>>(`/workspaces/${id}/messages/${messageId}`).then(r=>r.data),read:(id:number,messageId:number)=>api.post<ApiResponse<any[]>>(`/workspaces/${id}/messages/${messageId}/read`).then(r=>r.data),receipts:(id:number,messageId:number)=>api.get<ApiResponse<any[]>>(`/workspaces/${id}/messages/${messageId}/receipts`).then(r=>r.data),unreadCount:(id:number)=>api.get<ApiResponse<{unreadCount:number}>>(`/workspaces/${id}/messages/unread-count`).then(r=>r.data)};
export const activityApi={list:(id:number)=>api.get<ApiResponse<any[]>>(`/workspaces/${id}/activity`).then(r=>r.data)};
export const notificationApi={list:()=>api.get<ApiResponse<{items:any[];unreadCount:number}>>('/notifications').then(r=>r.data),read:(id:number)=>api.patch<ApiResponse<null>>(`/notifications/${id}/read`).then(r=>r.data),readAll:()=>api.patch<ApiResponse<null>>('/notifications/read-all').then(r=>r.data)};
export const dashboardApi={summary:()=>api.get<ApiResponse<any>>('/dashboard/summary').then(r=>r.data)};
export const aiApi={
 summary:(id:number)=>api.post<ApiResponse<{summary:string;generated:boolean;source:'local'|'provider'|'unavailable'}>>(`/workspaces/${id}/ai/summary`).then(r=>r.data),
 actions:(id:number)=>api.post<ApiResponse<{summary:string;generated:boolean;source:'local'|'provider'|'unavailable'}>>(`/workspaces/${id}/ai/action-items`).then(r=>r.data),
 questions:(id:number)=>api.post<ApiResponse<{summary:string;generated:boolean;source:'local'|'provider'|'unavailable'}>>(`/workspaces/${id}/ai/questions`).then(r=>r.data),
 taskSuggestions:(id:number)=>api.post<ApiResponse<{summary:string;generated:boolean;source:'local'|'provider'|'unavailable'}>>(`/workspaces/${id}/ai/task-suggestions`).then(r=>r.data)
};
export const searchApi={workspace:(id:number,q:string)=>api.get<ApiResponse<any>>(`/workspaces/${id}/search`,{params:{q}}).then(r=>r.data)};
export const attachmentApi={
 list:(cardId:number)=>api.get<ApiResponse<any[]>>(`/cards/${cardId}/attachments`).then(r=>r.data),
 upload:(cardId:number,file:File)=>{const body=new FormData();body.append('file',file);return api.post<ApiResponse<any>>(`/cards/${cardId}/attachments`,body,{headers:{'Content-Type':'multipart/form-data'}}).then(r=>r.data)},
 download:(attachmentId:number)=>api.get(`/attachments/${attachmentId}`,{responseType:'blob'}).then(r=>r.data),
 remove:(attachmentId:number)=>api.delete<ApiResponse<null>>(`/attachments/${attachmentId}`).then(r=>r.data)
};
