// Mock Authentication (Lab 05 - Giai đoạn 1)
// Tổ chức tập trung tại một vị trí để thuận tiện thay thế bằng Auth Service / JWT ở các Lab tiếp theo.

const STORAGE_KEY = "fastship_mock_role";

const MOCK_USERS = {
  Admin: {
    id: 1,
    username: "admin",
    fullName: "Vương Nguyễn Trường Hưng",
    role: "Admin",
    customerId: null,
  },
  Client: {
    id: 2,
    username: "an.nguyen",
    fullName: "Nguyễn Văn An",
    role: "Client",
    customerId: 1,
  },
};

export const getCurrentUser = () => {
  try {
    const savedRole = localStorage.getItem(STORAGE_KEY);
    if (savedRole && MOCK_USERS[savedRole]) {
      return MOCK_USERS[savedRole];
    }
  } catch {
    // ignore storage errors
  }
  return MOCK_USERS.Admin;
};

export const switchMockRole = (role) => {
  const nextUser = MOCK_USERS[role] || MOCK_USERS.Admin;
  try {
    localStorage.setItem(STORAGE_KEY, nextUser.role);
  } catch {
    // ignore storage errors
  }
  return nextUser;
};

export const getMockUsers = () => Object.values(MOCK_USERS);
