import {beforeEach,describe,it,expect} from 'vitest';
import {useAppStore} from './store';

describe('SyncSpace auth store',()=>{
 beforeEach(()=>{
  sessionStorage.clear();
  useAppStore.setState({user:null,workspaces:[]});
 });

 it('stores an authenticated user and token',()=>{
  const user={id:7,fullName:'Test User',email:'test@example.com'};
  useAppStore.getState().setAuth(user,'test-token');
  expect(useAppStore.getState().user).toEqual(user);
  expect(sessionStorage.getItem('syncspace_token')).toBe('test-token');
 });

 it('clears authentication state on logout',()=>{
  useAppStore.getState().setAuth({id:7,fullName:'Test User',email:'test@example.com'},'test-token');
  useAppStore.getState().logout();
  expect(useAppStore.getState().user).toBeNull();
  expect(sessionStorage.getItem('syncspace_token')).toBeNull();
 });
});
