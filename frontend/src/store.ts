import {create} from 'zustand';
import type {User,Workspace} from './types';
interface AppState { user:User|null; workspaces:Workspace[]; setAuth:(user:User,token:string)=>void; setWorkspaces:(w:Workspace[])=>void; logout:()=>void }
export const useAppStore=create<AppState>(set=>({user:null,workspaces:[],setAuth:(user,token)=>{sessionStorage.setItem('syncspace_token',token);set({user});},setWorkspaces:workspaces=>set({workspaces}),logout:()=>{sessionStorage.removeItem('syncspace_token');set({user:null,workspaces:[]});}}));
