import {Client} from '@stomp/stompjs';
import type {StompSubscription} from '@stomp/stompjs';

export type WebSocketStatus='connected'|'reconnecting'|'disconnected';

class WebSocketService {
 private client:Client|null=null;
 private subscriptions=new Map<string,StompSubscription>();
 private handlers=new Map<string,Set<(event:any)=>void>>();
 private statusCallback:(status:WebSocketStatus)=>void=()=>{};
 private notificationSubscription:StompSubscription|null=null;
 private notificationHandlers=new Set<(event:any)=>void>();

 connect(onStatus:(status:WebSocketStatus)=>void){
  this.statusCallback=onStatus;
  const token=sessionStorage.getItem('syncspace_token');
  if(!token||this.client?.active)return;
  const configuredUrl:string=import.meta.env.VITE_WS_URL||(import.meta.env.VITE_API_BASE_URL
   ? import.meta.env.VITE_API_BASE_URL.replace(/^http/, 'ws').replace(/\/api\/v1$/, '') + '/ws'
   : (import.meta.env.DEV?'ws://127.0.0.1:8080/ws':`${window.location.protocol==='https:'?'wss':'ws'}://${window.location.host}/ws`));
  this.client=new Client({
   brokerURL:configuredUrl.replace(/^http:/,'ws:').replace(/^https:/,'wss:'),
   connectHeaders:{Authorization:`Bearer ${token}`},
   reconnectDelay:1000,
   heartbeatIncoming:10000,
   heartbeatOutgoing:10000,
   onConnect:()=>{onStatus('connected');this.subscriptions.clear();this.handlers.forEach((handlers,key)=>{this.activateSubscription(key,handlers);handlers.forEach(handler=>handler({eventType:'RECONNECTED',payload:{}}))});this.activateNotificationSubscription()},
   onStompError:()=>onStatus('disconnected'),
   onWebSocketClose:()=>onStatus('reconnecting'),
  });
  this.client.activate();
 }

 subscribe(workspaceId:number,onEvent:(event:any)=>void):()=>void{
  const key=`workspace-${workspaceId}`;
  const handlers=this.handlers.get(key)||new Set<(event:any)=>void>();
  handlers.add(onEvent);
  this.handlers.set(key,handlers);
  if(this.client?.connected&&!this.subscriptions.has(key))this.activateSubscription(key,handlers);
  return ()=>this.removeHandler(key,onEvent);
 }

 subscribeNotifications(onEvent:(event:any)=>void):()=>void{
  this.notificationHandlers.add(onEvent);
  if(this.client?.connected&&!this.notificationSubscription)this.activateNotificationSubscription();
  return ()=>{this.notificationHandlers.delete(onEvent);if(this.notificationHandlers.size===0){this.notificationSubscription?.unsubscribe();this.notificationSubscription=null;}};
 }

 private activateNotificationSubscription(){
  if(!this.client?.connected)return;
  this.notificationSubscription?.unsubscribe();
  this.notificationSubscription=this.client.subscribe('/user/queue/notifications',message=>{
   try{const event=JSON.parse(message.body);this.notificationHandlers.forEach(handler=>handler(event));}catch(e){console.error('Invalid notification WebSocket event',e);}
  });
 }

 private activateSubscription(key:string,handlers:Set<(event:any)=>void>){
  if(!this.client?.connected)return;
  const workspaceId=Number(key.replace('workspace-',''));
  const subscription=this.client.subscribe(`/topic/workspaces/${workspaceId}`,message=>{
   try{const event=JSON.parse(message.body);handlers.forEach(handler=>handler(event));}catch(e){console.error('Invalid workspace WebSocket event',e);}
  });
  this.subscriptions.set(key,subscription);
 }

 private removeHandler(key:string,handler:(event:any)=>void){
  const handlers=this.handlers.get(key);
  handlers?.delete(handler);
  if(handlers?.size===0){
   this.subscriptions.get(key)?.unsubscribe();
   this.subscriptions.delete(key);
   this.handlers.delete(key);
  }
 }

 publish(destination:string,payload:any){
  if(this.client?.connected)this.client.publish({destination,body:JSON.stringify(payload)});
 }

 unsubscribeWorkspace(workspaceId:number){
  const key=`workspace-${workspaceId}`;
  this.subscriptions.get(key)?.unsubscribe();
  this.subscriptions.delete(key);
  this.handlers.delete(key);
 }

 disconnect(){
  this.subscriptions.clear();
  this.handlers.clear();
  this.notificationSubscription?.unsubscribe();
  this.notificationSubscription=null;
  this.notificationHandlers.clear();
  void this.client?.deactivate();
  this.client=null;
  this.statusCallback('disconnected');
 }
}
export const websocketService=new WebSocketService();
