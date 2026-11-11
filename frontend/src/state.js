import { api, storedUserId, storeUserId } from './api.js';

let users = [];
let currentUser = null;

export async function loadUsers() {
  users = await api.users();
  const savedId = storedUserId();
  currentUser = users.find((user) => user.id === savedId) || users[0] || null;
  if (currentUser) {
    storeUserId(currentUser.id);
  }
  return users;
}

export function getUsers() {
  return users;
}

export function getCurrentUser() {
  return currentUser;
}

export function selectUser(userId) {
  currentUser = users.find((user) => user.id === Number(userId)) || currentUser;
  if (currentUser) {
    storeUserId(currentUser.id);
  }
}

export function isInstructor() {
  return currentUser !== null && currentUser.role === 'INSTRUCTOR';
}

export function isStudent() {
  return currentUser !== null && currentUser.role === 'STUDENT';
}
