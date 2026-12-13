import {create} from 'zustand';
import type {User,Workspace} from './types';
interface AppState { user:User|null; workspaces:Workspace[]; setAuth:(user:User)=>void; setWorkspaces:(w:Workspace[])=>void; logout:()=>void }
export const useAppStore=create<AppState>(set=>({user:null,workspaces:[],setAuth:user=>set({user}),setWorkspaces:workspaces=>set({workspaces}),logout:()=>set({user:null,workspaces:[]})}));
